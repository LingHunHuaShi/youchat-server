package com.zzh.youchatbackend.common.storage.firestore;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.FirestoreOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(
   name = {"youchat.storage.type"},
   havingValue = "firestore",
   matchIfMissing = true
)
public class FirestoreConfig {
   private static final Logger log = LoggerFactory.getLogger(FirestoreConfig.class);
   @Value("${youchat.firestore.project-id}")
   private String projectId;
   @Value("${youchat.firestore.database-id}")
   private String databaseId;

   @Bean(
      destroyMethod = "close"
   )
   public Firestore firestore() {
      log.info("Initializing Firestore connector: projectId={}, databaseId={}", this.projectId, this.databaseId);
      return FirestoreOptions.newBuilder().setProjectId(this.projectId).setDatabaseId(this.databaseId).build().getService();
   }
}
