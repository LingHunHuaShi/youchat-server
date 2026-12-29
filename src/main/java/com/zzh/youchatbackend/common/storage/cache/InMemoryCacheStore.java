package com.zzh.youchatbackend.common.storage.cache;

import com.zzh.youchatbackend.common.storage.CacheStore;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
   name = {"youchat.cache.type"},
   havingValue = "memory",
   matchIfMissing = true
)
public class InMemoryCacheStore implements CacheStore {
   private final ConcurrentHashMap<String, InMemoryCacheStore.ExpiringValue> captchas = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<String, Long> blacklistedTokens = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<String, InMemoryCacheStore.WindowCounter> rateLimits = new ConcurrentHashMap<>();

   @Override
   public void putCaptcha(String uuid, String code, long ttlSeconds) {
      this.cleanupExpired();
      this.captchas.put(uuid, new InMemoryCacheStore.ExpiringValue(code.toUpperCase(), System.currentTimeMillis() + ttlSeconds * 1000L));
   }

   @Override
   public boolean consumeCaptcha(String uuid, String code) {
      if (uuid != null && code != null) {
         InMemoryCacheStore.ExpiringValue value = this.captchas.remove(uuid);
         return value != null && System.currentTimeMillis() <= value.expiresAtMs() ? value.value().equalsIgnoreCase(code.trim()) : false;
      } else {
         return false;
      }
   }

   @Override
   public void blacklistToken(String jti, long ttlSeconds) {
      if (jti != null && !jti.isBlank()) {
         long expiresAt = System.currentTimeMillis() + Math.max(1L, ttlSeconds) * 1000L;
         this.blacklistedTokens.put(jti, expiresAt);
      }
   }

   @Override
   public boolean isTokenBlacklisted(String jti) {
      if (jti != null && !jti.isBlank()) {
         Long expiresAt = this.blacklistedTokens.get(jti);
         if (expiresAt == null) {
            return false;
         } else if (System.currentTimeMillis() > expiresAt) {
            this.blacklistedTokens.remove(jti);
            return false;
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   @Override
   public boolean checkRateLimit(String key, int maxRequests, long windowSeconds) {
      long now = System.currentTimeMillis();
      long windowMs = windowSeconds * 1000L;
      boolean[] allowed = new boolean[]{true};
      this.rateLimits.compute(key, (k, existing) -> {
         if (existing == null || now - existing.windowStartMs() >= windowMs) {
            return new InMemoryCacheStore.WindowCounter(1, now);
         } else if (existing.count() >= maxRequests) {
            allowed[0] = false;
            return (InMemoryCacheStore.WindowCounter)existing;
         } else {
            return new InMemoryCacheStore.WindowCounter(existing.count() + 1, existing.windowStartMs());
         }
      });
      return allowed[0];
   }

   private void cleanupExpired() {
      long now = System.currentTimeMillis();
      if (this.captchas.size() > 1024) {
         this.captchas.entrySet().removeIf(e -> now > e.getValue().expiresAtMs());
      }

      if (this.blacklistedTokens.size() > 4096) {
         this.blacklistedTokens.entrySet().removeIf(e -> now > e.getValue());
      }

      if (this.rateLimits.size() > 4096) {
         this.rateLimits.entrySet().removeIf(e -> now - e.getValue().windowStartMs() > 300000L);
      }
   }

   private static record ExpiringValue(String value, long expiresAtMs) {
   }

   private static record WindowCounter(int count, long windowStartMs) {
   }
}
