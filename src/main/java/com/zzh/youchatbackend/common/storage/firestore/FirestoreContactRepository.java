package com.zzh.youchatbackend.common.storage.firestore;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.ContactRepository;
import com.zzh.youchatbackend.module.chat.entity.enums.ContactStatusEnum;
import com.zzh.youchatbackend.module.chat.entity.enums.UserContactEnum;
import com.zzh.youchatbackend.module.chat.entity.po.Contact;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = {"youchat.storage.type"}, havingValue = "firestore", matchIfMissing = true)
public class FirestoreContactRepository implements ContactRepository {
   static final String COLLECTION = "contacts";
   private final Firestore firestore;

   public FirestoreContactRepository(Firestore firestore) {
      this.firestore = firestore;
   }

   private String docId(String uid, String contactId) {
      return FirestoreSupport.safeDocId(uid + "_" + contactId);
   }

   @Override
   public Optional<Contact> find(String uid, String contactId) {
      try {
         DocumentSnapshot doc = this.firestore.collection(COLLECTION).document(this.docId(uid, contactId)).get().get();
         return doc.exists() && doc.getData() != null ? Optional.of(this.toContact(doc.getData())) : Optional.empty();
      } catch (ExecutionException | InterruptedException var4) {
         throw this.error("find", var4);
      }
   }

   @Override
   public List<Contact> listByUid(String uid) {
      try {
         List<QueryDocumentSnapshot> docs = this.firestore.collection(COLLECTION).whereEqualTo("uid", uid).get().get().getDocuments();
         List<Contact> list = new ArrayList<>(docs.size());
         for (QueryDocumentSnapshot doc : docs) {
            list.add(this.toContact(doc.getData()));
         }
         return list;
      } catch (ExecutionException | InterruptedException var6) {
         throw this.error("listByUid", var6);
      }
   }

   @Override
   public Contact upsert(Contact contact) {
      try {
         Map<String, Object> map = new HashMap<>();
         map.put("uid", contact.getUid());
         map.put("contactId", contact.getContactId());
         map.put("contactType", (contact.getContactType() == null ? UserContactEnum.USER : contact.getContactType()).name());
         map.put("status", (contact.getStatus() == null ? ContactStatusEnum.NORMAL : contact.getStatus()).name());
         map.put("createTime", FirestoreSupport.toEpochMillis(contact.getCreateTime()));
         map.put("updateTime", FirestoreSupport.toEpochMillis(contact.getUpdateTime()));
         map.put("remark", contact.getRemark());
         map.put("groupName", contact.getGroupName());
         this.firestore.collection(COLLECTION).document(this.docId(contact.getUid(), contact.getContactId())).set(map).get();
         return contact;
      } catch (ExecutionException | InterruptedException var3) {
         throw this.error("upsert", var3);
      }
   }

   @Override
   public void delete(String uid, String contactId) {
      try {
         this.firestore.collection(COLLECTION).document(this.docId(uid, contactId)).delete().get();
      } catch (ExecutionException | InterruptedException var4) {
         throw this.error("delete", var4);
      }
   }

   private Contact toContact(Map<String, Object> data) {
      String ct = FirestoreSupport.getString(data, "contactType");
      String st = FirestoreSupport.getString(data, "status");
      return Contact.builder()
         .uid(FirestoreSupport.getString(data, "uid"))
         .contactId(FirestoreSupport.getString(data, "contactId"))
         .contactType(ct == null ? UserContactEnum.USER : UserContactEnum.valueOf(ct))
         .status(st == null ? ContactStatusEnum.NORMAL : ContactStatusEnum.valueOf(st))
         .createTime(FirestoreSupport.fromEpochMillis(data.get("createTime")))
         .updateTime(FirestoreSupport.fromEpochMillis(data.get("updateTime")))
         .remark(FirestoreSupport.getString(data, "remark"))
         .groupName(FirestoreSupport.getString(data, "groupName"))
         .build();
   }

   private BusinessException error(String op, Exception e) {
      if (e instanceof InterruptedException) {
         Thread.currentThread().interrupt();
      }
      return new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Firestore error during contact " + op, e);
   }
}
