package com.zzh.youchatbackend.common.storage.firestore;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.RefreshTokenRecord;
import com.zzh.youchatbackend.common.storage.RefreshTokenRepository;
import java.util.HashMap;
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
public class FirestoreRefreshTokenRepository implements RefreshTokenRepository {
   static final String COLLECTION = "refresh_tokens";
   private final Firestore firestore;

   public FirestoreRefreshTokenRepository(Firestore firestore) {
      this.firestore = firestore;
   }

   @Override
   public void save(RefreshTokenRecord record) {
      try {
         Map<String, Object> map = new HashMap<>();
         map.put("tokenHash", record.getTokenHash());
         map.put("uid", record.getUid());
         map.put("expiresAt", record.getExpiresAt());
         map.put("revoked", record.isRevoked());
         map.put("createdAt", record.getCreatedAt());
         map.put("rotatedAt", record.getRotatedAt());
         if (record.getDeviceId() != null) {
            map.put("deviceId", record.getDeviceId());
         }
         this.firestore.collection("refresh_tokens").document(record.getTokenHash()).set(map).get();
      } catch (ExecutionException | InterruptedException var3) {
         throw this.error("save", var3);
      }
   }

   @Override
   public Optional<RefreshTokenRecord> findByTokenHash(String tokenHash) {
      try {
         DocumentSnapshot doc = this.firestore.collection("refresh_tokens").document(tokenHash).get().get();
         if (doc.exists() && doc.getData() != null) {
            Map<String, Object> d = doc.getData();
            return Optional.of(
               RefreshTokenRecord.builder()
                  .tokenHash(FirestoreSupport.getString(d, "tokenHash"))
                  .uid(FirestoreSupport.getString(d, "uid"))
                  .expiresAt(FirestoreSupport.getLong(d, "expiresAt", 0L))
                  .revoked(FirestoreSupport.getBoolean(d, "revoked", false))
                  .createdAt(FirestoreSupport.getLong(d, "createdAt", 0L))
                  .rotatedAt(FirestoreSupport.getLong(d, "rotatedAt", 0L))
                  .deviceId(FirestoreSupport.getString(d, "deviceId"))
                  .build()
            );
         } else {
            return Optional.empty();
         }
      } catch (ExecutionException | InterruptedException var4) {
         throw this.error("findByTokenHash", var4);
      }
   }

   @Override
   public void markRotated(String tokenHash, long rotatedAt) {
      try {
         this.firestore.collection("refresh_tokens").document(tokenHash).update(Map.of("revoked", true, "rotatedAt", rotatedAt)).get();
      } catch (ExecutionException | InterruptedException var4) {
         if (var4 instanceof InterruptedException) {
            Thread.currentThread().interrupt();
         }
      }
   }

   @Override
   public void revoke(String tokenHash) {
      try {
         this.firestore.collection("refresh_tokens").document(tokenHash).update(Map.of("revoked", true, "rotatedAt", 0L)).get();
      } catch (ExecutionException | InterruptedException var3) {
         if (var3 instanceof InterruptedException) {
            Thread.currentThread().interrupt();
         }
      }
   }

   @Override
   public void revokeAllForUser(String uid) {
      this.revokeAllForUserExcept(uid, null);
   }

   @Override
   public void revokeAllForUserExcept(String uid, String excludeTokenHash) {
      try {
         boolean hasExclude = excludeTokenHash != null && !excludeTokenHash.isBlank();
         for (QueryDocumentSnapshot doc : this.firestore.collection("refresh_tokens").whereEqualTo("uid", uid).get().get().getDocuments()) {
            if (hasExclude && doc.getId().equals(excludeTokenHash)) {
               continue;
            }
            Map<String, Object> data = doc.getData();
            if (!Boolean.TRUE.equals(doc.getBoolean("revoked")) || FirestoreSupport.getLong(data, "rotatedAt", 0L) > 0L) {
               doc.getReference().update(Map.of("revoked", true, "rotatedAt", 0L)).get();
            }
         }
      } catch (ExecutionException | InterruptedException var5) {
         throw this.error("revokeAllForUserExcept", var5);
      }
   }

   private BusinessException error(String op, Exception e) {
      if (e instanceof InterruptedException) {
         Thread.currentThread().interrupt();
      }

      return new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Firestore error during refreshToken " + op, e);
   }
}
