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
   public void revoke(String tokenHash) {
      try {
         this.firestore.collection("refresh_tokens").document(tokenHash).update("revoked", true).get();
      } catch (ExecutionException | InterruptedException var3) {
         if (var3 instanceof InterruptedException) {
            Thread.currentThread().interrupt();
         }
      }
   }

   @Override
   public void revokeAllForUser(String uid) {
      try {
         for (QueryDocumentSnapshot doc : this.firestore.collection("refresh_tokens").whereEqualTo("uid", uid).get().get().getDocuments()) {
            if (!Boolean.TRUE.equals(doc.getBoolean("revoked"))) {
               doc.getReference().update("revoked", true).get();
            }
         }
      } catch (ExecutionException | InterruptedException var5) {
         throw this.error("revokeAllForUser", var5);
      }
   }

   private BusinessException error(String op, Exception e) {
      if (e instanceof InterruptedException) {
         Thread.currentThread().interrupt();
      }

      return new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Firestore error during refreshToken " + op, e);
   }
}
