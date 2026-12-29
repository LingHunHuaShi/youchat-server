package com.zzh.youchatbackend.common.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;

@Configuration
@ConditionalOnProperty(
   name = {"youchat.cache.type"},
   havingValue = "redis"
)
public class RedisConfig<V> {
   @Bean({"redisTemplate"})
   public RedisTemplate<String, V> redisTemplate(RedisConnectionFactory redisConnectionFactory) {
      RedisTemplate<String, V> redisTemplate = new RedisTemplate<>();
      redisTemplate.setConnectionFactory(redisConnectionFactory);
      redisTemplate.setKeySerializer(RedisSerializer.string());
      redisTemplate.setValueSerializer(RedisSerializer.json());
      redisTemplate.setHashKeySerializer(RedisSerializer.string());
      redisTemplate.setHashValueSerializer(RedisSerializer.json());
      redisTemplate.afterPropertiesSet();
      return redisTemplate;
   }
}
