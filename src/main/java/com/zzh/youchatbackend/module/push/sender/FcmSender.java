package com.zzh.youchatbackend.module.push.sender;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.auth.oauth2.GoogleCredentials;
import com.zzh.youchatbackend.module.push.entity.PushDevice;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Firebase Cloud Messaging HTTP v1 sender (Android).
 *
 * <p>Authenticates with Application Default Credentials (the Cloud Run service account), so no key file is
 * needed in production. The service account needs the {@code cloudmessaging.messages.create} permission
 * (e.g. role {@code roles/firebasecloudmessaging.admin}) on the Firebase project.
 *
 * <p>Sends <b>data-only</b> high-priority messages so the Android client always builds the notification itself
 * (consistent grouping, channels and tap-to-open behaviour in foreground, background and killed states).
 */
@Component
public class FcmSender {
   private static final Logger log = LoggerFactory.getLogger(FcmSender.class);
   private static final String SCOPE = "https://www.googleapis.com/auth/firebase.messaging";

   private final ObjectMapper objectMapper;
   private final boolean enabled;
   private final String projectId;
   private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
   private volatile GoogleCredentials credentials;
   private volatile long credentialsFailedAt;

   public FcmSender(
      ObjectMapper objectMapper,
      @Value("${youchat.push.fcm.enabled:true}") boolean enabled,
      @Value("${youchat.push.fcm.project-id:}") String projectId
   ) {
      this.objectMapper = objectMapper;
      this.enabled = enabled;
      this.projectId = projectId;
   }

   public boolean isConfigured() {
      return this.enabled && this.projectId != null && !this.projectId.isBlank() && System.currentTimeMillis() - this.credentialsFailedAt > 300_000L;
   }

   public PushResult send(PushDevice device, PushPayload payload) {
      if (!this.isConfigured()) {
         return PushResult.NOT_CONFIGURED;
      }
      try {
         String accessToken = this.accessToken();
         if (accessToken == null) {
            return PushResult.NOT_CONFIGURED;
         }

         Map<String, String> data = new HashMap<>();
         if (payload.data() != null) {
            data.putAll(payload.data());
         }
         data.put("type", payload.type());
         data.put("title", payload.title() == null ? "" : payload.title());
         data.put("body", payload.body() == null ? "" : payload.body());
         data.put("badge", String.valueOf(payload.badge()));
         data.put("sound", String.valueOf(payload.sound()));
         if (payload.threadId() != null) {
            data.put("threadId", payload.threadId());
         }

         Map<String, Object> message = Map.of(
            "message",
            Map.of(
               "token", device.getToken(),
               "data", data,
               "android", Map.of("priority", "HIGH", "ttl", "86400s")
            )
         );

         HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create("https://fcm.googleapis.com/v1/projects/" + this.projectId + "/messages:send"))
            .timeout(Duration.ofSeconds(15))
            .header("Authorization", "Bearer " + accessToken)
            .header("Content-Type", "application/json; UTF-8")
            .POST(HttpRequest.BodyPublishers.ofString(this.objectMapper.writeValueAsString(message)))
            .build();
         HttpResponse<String> response = this.httpClient.send(request, HttpResponse.BodyHandlers.ofString());
         int status = response.statusCode();
         if (status >= 200 && status < 300) {
            return PushResult.OK;
         }
         String body = response.body() == null ? "" : response.body();
         if (status == 404 || body.contains("UNREGISTERED") || (status == 400 && body.contains("registration token"))) {
            log.info("FCM token invalid, removing device {} (status={})", device.getDeviceKey(), status);
            return PushResult.INVALID_TOKEN;
         }
         log.warn("FCM send failed: status={}, body={}", status, abbreviate(body));
         return PushResult.ERROR;
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
         return PushResult.ERROR;
      } catch (Exception e) {
         log.warn("FCM send error: {}", e.getMessage());
         return PushResult.ERROR;
      }
   }

   private String accessToken() {
      try {
         GoogleCredentials c = this.credentials;
         if (c == null) {
            synchronized (this) {
               if (this.credentials == null) {
                  this.credentials = GoogleCredentials.getApplicationDefault().createScoped(List.of(SCOPE));
               }
               c = this.credentials;
            }
         }
         c.refreshIfExpired();
         return c.getAccessToken() == null ? null : c.getAccessToken().getTokenValue();
      } catch (Exception e) {
         log.warn("FCM paused for 5 minutes: Application Default Credentials unavailable ({})", e.getMessage());
         this.credentialsFailedAt = System.currentTimeMillis();
         return null;
      }
   }

   private static String abbreviate(String s) {
      return s.length() > 500 ? s.substring(0, 500) + "..." : s;
   }
}
