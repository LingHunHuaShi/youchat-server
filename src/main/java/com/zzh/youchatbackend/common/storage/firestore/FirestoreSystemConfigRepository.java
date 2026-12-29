package com.zzh.youchatbackend.common.storage.firestore;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.RsaKeyPairRecord;
import com.zzh.youchatbackend.common.storage.SystemConfigRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.function.Supplier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(
   name = {"youchat.storage.type"},
   havingValue = "firestore",
   matchIfMissing = true
)
public class FirestoreSystemConfigRepository implements SystemConfigRepository {
   static final String COLLECTION = "_system_config";
   static final String RSA_DOC_ID = "jwt_rsa_keypair";
   private final Firestore firestore;

   public FirestoreSystemConfigRepository(Firestore firestore) {
      this.firestore = firestore;
   }

   @Override
   public RsaKeyPairRecord getOrCreateRsaKeyPair(Supplier<RsaKeyPairRecord> generator) {
      DocumentReference ref = this.firestore.collection("_system_config").document("jwt_rsa_keypair");

      try {
         return this.firestore
            .<RsaKeyPairRecord>runTransaction(
               tx -> {
                  DocumentSnapshot snap = tx.get(ref).get();
                  if (snap.exists() && snap.getData() != null) {
                     Map<String, Object> d = snap.getData();
                     return RsaKeyPairRecord.builder()
                        .publicKeyPem(FirestoreSupport.getString(d, "publicKeyPem"))
                        .privateKeyPem(FirestoreSupport.getString(d, "privateKeyPem"))
                        .updatedAt(FirestoreSupport.getLong(d, "updatedAt", 0L))
                        .build();
                  } else {
                     RsaKeyPairRecord generated = generator.get();
                     Map<String, Object> map = new HashMap<>();
                     map.put("publicKeyPem", generated.getPublicKeyPem());
                     map.put("privateKeyPem", generated.getPrivateKeyPem());
                     map.put("updatedAt", generated.getUpdatedAt());
                     tx.set(ref, map);
                     return generated;
                  }
               }
            )
            .get();
      } catch (ExecutionException | InterruptedException var4) {
         if (var4 instanceof InterruptedException) {
            Thread.currentThread().interrupt();
         }

         throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Firestore error loading JWT RSA keypair", var4);
      }
   }
}
