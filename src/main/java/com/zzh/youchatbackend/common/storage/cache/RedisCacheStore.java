package com.zzh.youchatbackend.common.storage.cache;

import com.zzh.youchatbackend.common.storage.CacheStore;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
   name = {"youchat.cache.type"},
   havingValue = "redis"
)
public class RedisCacheStore implements CacheStore {
   private final RedisTemplate<String, Object> redisTemplate;

   public RedisCacheStore(RedisTemplate<String, Object> redisTemplate) {
      this.redisTemplate = redisTemplate;
   }

   @Override
   public void putCaptcha(String uuid, String code, long ttlSeconds) {
      String key = "youchat:captcha:" + uuid;
      this.redisTemplate.opsForValue().set(key, code.toUpperCase(), ttlSeconds, TimeUnit.SECONDS);
   }

   @Override
   public boolean consumeCaptcha(String uuid, String code) {
      if (uuid != null && code != null) {
         String key = "youchat:captcha:" + uuid;
         Object stored = this.redisTemplate.opsForValue().getAndDelete(key);
         return stored != null && stored.toString().equalsIgnoreCase(code.trim());
      } else {
         return false;
      }
   }

   @Override
   public void blacklistToken(String jti, long ttlSeconds) {
      if (jti != null && !jti.isBlank()) {
         String key = "youchat:user:token_blacklist:" + jti;
         this.redisTemplate.opsForValue().set(key, "1", Math.max(1L, ttlSeconds), TimeUnit.SECONDS);
      }
   }

   @Override
   public boolean isTokenBlacklisted(String jti) {
      if (jti != null && !jti.isBlank()) {
         String key = "youchat:user:token_blacklist:" + jti;
         return Boolean.TRUE.equals(this.redisTemplate.hasKey(key));
      } else {
         return true;
      }
   }

   @Override
   public boolean checkRateLimit(String key, int maxRequests, long windowSeconds) {
      String redisKey = "youchat:rl:" + key;
      Long count = this.redisTemplate.opsForValue().increment(redisKey);
      if (count != null && count == 1L) {
         this.redisTemplate.expire(redisKey, windowSeconds, TimeUnit.SECONDS);
      }

      return count != null && count <= (long)maxRequests;
   }
}
