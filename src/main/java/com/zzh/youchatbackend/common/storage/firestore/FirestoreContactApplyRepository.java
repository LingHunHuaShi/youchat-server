package com.zzh.youchatbackend.common.storage.firestore;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.ContactApplyRepository;
import com.zzh.youchatbackend.module.chat.entity.enums.ContactApplyStatusEnum;
import com.zzh.youchatbackend.module.chat.entity.enums.UserContactEnum;
import com.zzh.youchatbackend.module.chat.entity.po.ContactApply;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(
   name = {"youchat.storage.type"},
   havingValue = "firestore",
   matchIfMissing = true
)
public class FirestoreContactApplyRepository implements ContactApplyRepository {
   static final String COLLECTION = "contact_applies";
   private final Firestore firestore;
   private final AtomicLong seq = new AtomicLong(System.currentTimeMillis() * 1000L);

   public FirestoreContactApplyRepository(Firestore firestore) {
      this.firestore = firestore;
   }

   @Override
   public ContactApply save(ContactApply apply) {
      if (apply.getApplyId() == null) {
         apply.setApplyId(this.seq.incrementAndGet());
      }

      try {
         Map<String, Object> map = new HashMap<>();
         map.put("applyId", apply.getApplyId());
         map.put("applicantId", apply.getApplicantId());
         map.put("contactId", apply.getContactId());
         map.put("contactType", (apply.getContactType() == null ? UserContactEnum.USER : apply.getContactType()).name());
         map.put("applyTime", FirestoreSupport.toEpochMillis(apply.getApplyTime()));
         map.put("status", (apply.getStatus() == null ? ContactApplyStatusEnum.NOT_OPERATED : apply.getStatus()).name());
         map.put("operatorId", apply.getOperatorId());
         map.put("applyInfo", apply.getApplyInfo());
         this.firestore.collection("contact_applies").document(String.valueOf(apply.getApplyId())).set(map).get();
         return apply;
      } catch (ExecutionException | InterruptedException var3) {
         throw this.error("save", var3);
      }
   }

   @Override
   public Optional<ContactApply> findById(long applyId) {
      try {
         DocumentSnapshot doc = this.firestore.collection("contact_applies").document(String.valueOf(applyId)).get().get();
         return doc.exists() ? Optional.of(this.toApply(doc.getData())) : Optional.empty();
      } catch (ExecutionException | InterruptedException var4) {
         throw this.error("findById", var4);
      }
   }

   @Override
   public Optional<ContactApply> findPending(String applicantId, String contactId) {
      return this.listIncoming(contactId)
         .stream()
         .filter(a -> applicantId.equals(a.getApplicantId()))
         .filter(a -> a.getStatus() == ContactApplyStatusEnum.NOT_OPERATED)
         .findFirst();
   }

   @Override
   public List<ContactApply> listIncoming(String contactId) {
      return this.listBySingleField("contactId", contactId);
   }

   @Override
   public List<ContactApply> listOutgoing(String applicantId) {
      return this.listBySingleField("applicantId", applicantId);
   }

   @Override
   public ContactApply updateStatus(long applyId, ContactApplyStatusEnum status, String operatorId) {
      try {
         this.firestore.collection("contact_applies").document(String.valueOf(applyId)).update("status", status.name(), "operatorId", operatorId).get();
         return this.findById(applyId).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Friend request not found"));
      } catch (ExecutionException | InterruptedException var6) {
         throw this.error("updateStatus", var6);
      }
   }

   private List<ContactApply> listBySingleField(String field, String value) {
      try {
         List<QueryDocumentSnapshot> docs = this.firestore.collection("contact_applies").whereEqualTo(field, value).get().get().getDocuments();
         List<ContactApply> list = new ArrayList<>(docs.size());

         for (QueryDocumentSnapshot doc : docs) {
            list.add(this.toApply(doc.getData()));
         }

         list.sort(Comparator.comparing(ContactApply::getApplyTime, Comparator.nullsLast(Comparator.reverseOrder())));
         return list;
      } catch (ExecutionException | InterruptedException var7) {
         throw this.error("listBySingleField", var7);
      }
   }

   private ContactApply toApply(Map<String, Object> data) {
      String ct = FirestoreSupport.getString(data, "contactType");
      String st = FirestoreSupport.getString(data, "status");
      return ContactApply.builder()
         .applyId(FirestoreSupport.getLong(data, "applyId", 0L))
         .applicantId(FirestoreSupport.getString(data, "applicantId"))
         .contactId(FirestoreSupport.getString(data, "contactId"))
         .contactType(ct == null ? UserContactEnum.USER : UserContactEnum.valueOf(ct))
         .applyTime(FirestoreSupport.fromEpochMillis(data.get("applyTime")))
         .status(st == null ? ContactApplyStatusEnum.NOT_OPERATED : ContactApplyStatusEnum.valueOf(st))
         .operatorId(FirestoreSupport.getString(data, "operatorId"))
         .applyInfo(FirestoreSupport.getString(data, "applyInfo"))
         .build();
   }

   private BusinessException error(String op, Exception e) {
      if (e instanceof InterruptedException) {
         Thread.currentThread().interrupt();
      }

      return new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Firestore error during contactApply " + op, e);
   }
}
