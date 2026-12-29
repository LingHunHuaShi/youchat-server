package com.zzh.youchatbackend.module.media.store;

import java.util.Optional;

public interface MediaBlobStore {
   String backendName();

   void putObject(String key, byte[] bytes, String contentType);

   Optional<byte[]> getObject(String key);

   boolean exists(String key);

   void deleteObject(String key);

   default boolean supportsDirectObjectStorageUrls() {
      return false;
   }

   default String presignPutUrl(String key, String contentType, long ttlSeconds) {
      return null;
   }

   default String presignGetUrl(String key, long ttlSeconds) {
      return null;
   }
}
