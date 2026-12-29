package com.zzh.youchatbackend.common.redis;

import com.zzh.youchatbackend.common.exception.RedisException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
   name = {"youchat.cache.type"},
   havingValue = "redis"
)
public class RedisUtils {
   public static Logger log = LoggerFactory.getLogger(RedisUtils.class);
   @Autowired
   private RedisTemplate<String, Object> redisTemplate;

   public boolean setString(String key, String value) {
      try {
         this.redisTemplate.opsForValue().set(key, value);
         return true;
      } catch (Exception var4) {
         log.error("redis error", (Throwable)var4);
         return false;
      }
   }

   public boolean setString(String key, String value, Long expired, TimeUnit timeUnit) {
      try {
         this.redisTemplate.opsForValue().set(key, value, expired, timeUnit);
         return true;
      } catch (Exception var6) {
         log.error("redis error", (Throwable)var6);
         return false;
      }
   }

   public boolean deleteString(String key) {
      try {
         return this.redisTemplate.delete(key);
      } catch (Exception var3) {
         log.error("redis error", (Throwable)var3);
         return false;
      }
   }

   public Object hget(String key, String item) {
      try {
         return this.redisTemplate.opsForHash().get(key, item);
      } catch (Exception var4) {
         log.error("redis error", (Throwable)var4);
         return null;
      }
   }

   public Map<Object, Object> hmget(String key) {
      try {
         return this.redisTemplate.<Object, Object>opsForHash().entries(key);
      } catch (Exception var3) {
         log.error("redis error", (Throwable)var3);
         return null;
      }
   }

   public boolean hmset(String key, Map<String, Object> map) {
      try {
         this.redisTemplate.<String, Object>opsForHash().putAll(key, map);
         return true;
      } catch (Exception var4) {
         log.error("redis error", (Throwable)var4);
         return false;
      }
   }

   public boolean hmset(String key, Map<String, Object> map, long time) {
      try {
         this.redisTemplate.<String, Object>opsForHash().putAll(key, map);
         if (time > 0L) {
            this.expire(key, time);
         }

         return true;
      } catch (Exception var6) {
         log.error("redis error", (Throwable)var6);
         return false;
      }
   }

   public boolean hset(String key, String item, Object value) {
      try {
         this.redisTemplate.<String, Object>opsForHash().put(key, item, value);
         return true;
      } catch (Exception var5) {
         log.error("redis error", (Throwable)var5);
         return false;
      }
   }

   public boolean hset(String key, String item, Object value, long time) {
      try {
         this.redisTemplate.<String, Object>opsForHash().put(key, item, value);
         if (time > 0L) {
            this.expire(key, time);
         }

         return true;
      } catch (Exception var7) {
         log.error("redis error", (Throwable)var7);
         return false;
      }
   }

   public Long hdel(String key, Object... item) {
      return this.redisTemplate.opsForHash().delete(key, item);
   }

   public boolean hHasKey(String key, String item) {
      return this.redisTemplate.opsForHash().hasKey(key, item);
   }

   public double hincr(String key, String item, double by) {
      return this.redisTemplate.opsForHash().increment(key, item, by);
   }

   public long hincr(String key, String item, long by) {
      return this.redisTemplate.opsForHash().increment(key, item, by);
   }

   public Boolean hExpire(String key, String item, long expireTime) {
      return this.expire(key + ":" + item, expireTime);
   }

   public double hdecr(String key, String item, double by) {
      return this.redisTemplate.opsForHash().increment(key, item, -by);
   }

   public Set<Object> sGet(String key) {
      try {
         return this.redisTemplate.opsForSet().members(key);
      } catch (Exception var3) {
         var3.printStackTrace();
         return null;
      }
   }

   public boolean sHasKey(String key, Object value) {
      try {
         return this.redisTemplate.opsForSet().isMember(key, value);
      } catch (Exception var4) {
         var4.printStackTrace();
         return false;
      }
   }

   public long sSet(String key, Object... values) {
      try {
         return this.redisTemplate.opsForSet().add(key, values);
      } catch (Exception var4) {
         var4.printStackTrace();
         return 0L;
      }
   }

   public long sSetAndTime(String key, long time, Object... values) {
      try {
         Long count = this.redisTemplate.opsForSet().add(key, values);
         if (time > 0L) {
            this.expire(key, time);
         }

         return count;
      } catch (Exception var6) {
         var6.printStackTrace();
         return 0L;
      }
   }

   public long sGetSetSize(String key) {
      try {
         return this.redisTemplate.opsForSet().size(key);
      } catch (Exception var3) {
         var3.printStackTrace();
         return 0L;
      }
   }

   public long setRemove(String key, Object... values) {
      try {
         Long count = this.redisTemplate.opsForSet().remove(key, values);
         return count;
      } catch (Exception var4) {
         var4.printStackTrace();
         return 0L;
      }
   }

   public List<Object> lGet(String key, long start, long end) {
      try {
         return this.redisTemplate.opsForList().range(key, start, end);
      } catch (Exception var7) {
         var7.printStackTrace();
         return null;
      }
   }

   public long lGetListSize(String key) {
      try {
         return this.redisTemplate.opsForList().size(key);
      } catch (Exception var3) {
         var3.printStackTrace();
         return 0L;
      }
   }

   public Object lGetIndex(String key, long index) {
      try {
         return this.redisTemplate.opsForList().index(key, index);
      } catch (Exception var5) {
         var5.printStackTrace();
         return null;
      }
   }

   public boolean lSet(String key, Object value) {
      try {
         this.redisTemplate.opsForList().rightPush(key, value);
         return true;
      } catch (Exception var4) {
         var4.printStackTrace();
         return false;
      }
   }

   public boolean lSet(String key, Object value, long time) {
      try {
         this.redisTemplate.opsForList().rightPush(key, value);
         if (time > 0L) {
            this.expire(key, time);
         }

         return true;
      } catch (Exception var6) {
         var6.printStackTrace();
         return false;
      }
   }

   public boolean lSet(String key, List<Object> value) {
      try {
         this.redisTemplate.opsForList().rightPushAll(key, value);
         return true;
      } catch (Exception var4) {
         var4.printStackTrace();
         return false;
      }
   }

   public boolean lSet(String key, List<Object> value, long time) {
      try {
         this.redisTemplate.opsForList().rightPushAll(key, value);
         if (time > 0L) {
            this.expire(key, time);
         }

         return true;
      } catch (Exception var6) {
         var6.printStackTrace();
         return false;
      }
   }

   public boolean lUpdateIndex(String key, long index, Object value) {
      try {
         this.redisTemplate.opsForList().set(key, index, value);
         return true;
      } catch (Exception var6) {
         var6.printStackTrace();
         return false;
      }
   }

   public long lRemove(String key, long count, Object value) {
      try {
         Long remove = this.redisTemplate.opsForList().remove(key, count, value);
         return remove;
      } catch (Exception var6) {
         var6.printStackTrace();
         return 0L;
      }
   }

   public boolean set(String key, String value) {
      try {
         this.redisTemplate.opsForValue().set(key, value);
         return true;
      } catch (Exception var4) {
         return false;
      }
   }

   public Boolean set(String key, String value, int expireTime) {
      try {
         this.redisTemplate.opsForValue().set(key, value, (long)expireTime, TimeUnit.SECONDS);
         return true;
      } catch (Exception var5) {
         return false;
      }
   }

   public boolean setObj(String key, Object value, int expireTime) {
      try {
         this.redisTemplate.opsForValue().set(key, value, (long)expireTime, TimeUnit.SECONDS);
         return true;
      } catch (Exception var5) {
         return false;
      }
   }

   public String get(String key) {
      try {
         Object value = this.redisTemplate.opsForValue().get(key);
         return value == null ? null : value.toString();
      } catch (Exception var3) {
         log.error("redis get错误", (Throwable)var3);
         return null;
      }
   }

   public Object getObj(String key) {
      try {
         return this.redisTemplate.opsForValue().get(key);
      } catch (Exception var3) {
         log.error("redis getObj错误", (Throwable)var3);
         throw new RedisException("redis错误" + var3.getMessage());
      }
   }

   public boolean del(String key) {
      try {
         return this.redisTemplate.delete(key);
      } catch (Exception var3) {
         return false;
      }
   }

   public Boolean exists(String key) {
      try {
         return this.redisTemplate.hasKey(key);
      } catch (Exception var3) {
         return false;
      }
   }

   public Boolean expire(String key, long expireTime) {
      try {
         this.redisTemplate.expire(key, expireTime, TimeUnit.SECONDS);
         return true;
      } catch (Exception var5) {
         return false;
      }
   }

   public Long ttl(String key) {
      try {
         return this.redisTemplate.getExpire(key);
      } catch (Exception var3) {
         return null;
      }
   }

   public Long incr(String key, long delta) {
      try {
         return this.redisTemplate.opsForValue().increment(key, delta);
      } catch (Exception var5) {
         return null;
      }
   }

   public boolean aquireLock(String lockKey, String userID, long expireTime) {
      long waitTime = 0L;
      boolean success = this.redisTemplate.opsForValue().setIfAbsent(lockKey, userID, expireTime, TimeUnit.MILLISECONDS);
      if (success) {
         return success;
      } else {
         while (!success && waitTime < 5000L) {
            success = this.redisTemplate.opsForValue().setIfAbsent(lockKey, userID, expireTime, TimeUnit.MILLISECONDS);
            waitTime += 100L;
         }

         return success;
      }
   }

   public void releaseLock(String lockKey, String userID) {
      String userIDFromRedis = (String)this.redisTemplate.opsForValue().get(lockKey);
      if (userID.equals(userIDFromRedis)) {
         this.redisTemplate.delete(lockKey);
      }
   }
}
