package com.zzh.youchatbackend.module.media.store;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnExpression("'${youchat.media.storage-type:${youchat.storage.type:firestore}}' == 'memory'")
public class InMemoryMediaBlobStore implements MediaBlobStore {
   private final ConcurrentHashMap<String, byte[]> store = new ConcurrentHashMap<>();

   @Override
   public String backendName() {
      return "memory";
   }

   @Override
   public void putObject(String key, byte[] bytes, String contentType) {
      this.store.put(key, bytes == null ? new byte[0] : bytes.clone());
   }

   @Override
   public Optional<byte[]> getObject(String key) {
      byte[] data = this.store.get(key);
      return data == null ? Optional.empty() : Optional.of(data.clone());
   }

   @Override
   public boolean exists(String key) {
      return this.store.containsKey(key);
   }

   @Override
   public void deleteObject(String key) {
      this.store.remove(key);
   }
}
