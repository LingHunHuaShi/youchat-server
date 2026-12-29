package com.zzh.youchatbackend.common.storage.firestore;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.zzh.youchatbackend.common.entity.enums.UniqueUidStatusEnum;
import com.zzh.youchatbackend.common.entity.po.UniqueUid;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.UniqueUidRepository;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(
   name = {"youchat.storage.type"},
   havingValue = "firestore",
   matchIfMissing = true
)
public class FirestoreUniqueUidRepository implements UniqueUidRepository {
   static final String COLLECTION = "unique_uids";
   private final Firestore firestore;

   public FirestoreUniqueUidRepository(Firestore firestore) {
      this.firestore = firestore;
   }

   @Override
   public Optional<UniqueUid> findByEmail(String email) {
      if (email != null && !email.isBlank()) {
         String key = FirestoreSupport.safeDocId(email.trim().toLowerCase(Locale.ROOT));

         try {
            DocumentSnapshot doc = this.firestore.collection("unique_uids").document(key).get().get();
            if (doc.exists() && doc.getData() != null) {
               Map<String, Object> data = doc.getData();
               UniqueUid uniqueUid = new UniqueUid();
               uniqueUid.setUid(FirestoreSupport.getString(data, "uid"));
               uniqueUid.setEmail(FirestoreSupport.getString(data, "email"));
               String st = FirestoreSupport.getString(data, "status");
               uniqueUid.setStatus(st == null ? UniqueUidStatusEnum.NOT_IN_USE : UniqueUidStatusEnum.valueOf(st));
               return Optional.of(uniqueUid);
            } else {
               return Optional.empty();
            }
         } catch (ExecutionException | InterruptedException var7) {
            if (var7 instanceof InterruptedException) {
               Thread.currentThread().interrupt();
            }

            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Firestore error during uniqueUid find", var7);
         }
      } else {
         return Optional.empty();
      }
   }

   @Override
   public void markInUse(String email) {
      String key = FirestoreSupport.safeDocId(email.trim().toLowerCase(Locale.ROOT));

      try {
         this.firestore.collection("unique_uids").document(key).update("status", UniqueUidStatusEnum.IN_USE.name()).get();
      } catch (ExecutionException | InterruptedException var4) {
         if (var4 instanceof InterruptedException) {
            Thread.currentThread().interrupt();
         }

         throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Firestore error during uniqueUid update", var4);
      }
   }
}
