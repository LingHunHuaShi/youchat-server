package com.zzh.youchatbackend.common.storage;

public interface CacheStore {
   void putCaptcha(String uuid, String code, long ttlSeconds);

   boolean consumeCaptcha(String uuid, String code);

   void blacklistToken(String jti, long ttlSeconds);

   boolean isTokenBlacklisted(String jti);

   boolean checkRateLimit(String key, int maxRequests, long windowSeconds);
}
