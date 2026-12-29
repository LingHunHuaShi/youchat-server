package com.zzh.youchatbackend.module.common.controller;

import com.zzh.youchatbackend.module.media.service.MediaService;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
   @Value("${youchat.storage.type:firestore}")
   private String storageType;
   @Value("${youchat.cache.type:memory}")
   private String cacheType;
   private final MediaService mediaService;

   public HealthController(MediaService mediaService) {
      this.mediaService = mediaService;
   }

   @GetMapping({"/health"})
   public ResponseEntity<Map<String, Object>> health() {
      return ResponseEntity.ok(Map.of(
         "status", "UP",
         "storage", this.storageType,
         "cache", this.cacheType,
         "mediaStorage", this.mediaService.activeBackendName(),
         "timestamp", System.currentTimeMillis()
      ));
   }
}
