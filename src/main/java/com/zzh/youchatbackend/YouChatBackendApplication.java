package com.zzh.youchatbackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableAsync
@SpringBootApplication(
   scanBasePackages = {"com.zzh.youchatbackend"}
)
@EnableScheduling
public class YouChatBackendApplication {
   public static void main(String[] args) {
      SpringApplication.run(YouChatBackendApplication.class, args);
   }
}
