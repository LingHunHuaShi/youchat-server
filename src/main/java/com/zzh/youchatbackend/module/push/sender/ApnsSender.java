package com.zzh.youchatbackend.module.push.sender;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zzh.youchatbackend.module.push.entity.PushDevice;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Direct Apple Push Notification service (APNs) HTTP/2 sender authenticated with an ES256 provider JWT (.p8 key).
 */
@Component
public class ApnsSender {
   private static final Logger log = LoggerFactory.getLogger(ApnsSender.class);
   private static final String HOST_PRODUCTION = "https://api.push.apple.com";
   private static final String HOST_SANDBOX = "https://api.sandbox.push.apple.com";
   private static final long JWT_CACHE_SECONDS = 45L * 60L;
   private static final Base64.Encoder B64_URL = Base64.getUrlEncoder().withoutPadding();

   private final ObjectMapper objectMapper;
   private final boolean enabled;
   private final String teamId;
   private final String keyId;
   private final String bundleId;
   private final String defaultEnvironment;
   private final PrivateKey privateKey;
   private final HttpClient httpClient;

   private volatile String cachedJwt;
   private volatile long cachedJwtIssuedAt;

   @Autowired
   public ApnsSender(
      ObjectMapper objectMapper,
      @Value("${youchat.push.apns.enabled:true}") boolean enabled,
      @Value("${youchat.push.apns.team-id:}") String teamId,
      @Value("${youchat.push.apns.key-id:}") String keyId,
      @Value("${youchat.push.apns.bundle-id:com.zzh.youchat}") String bundleId,
      @Value("${youchat.push.apns.private-key-p8:}") String privateKeyP8,
      @Value("${youchat.push.apns.private-key-base64:}") String privateKeyBase64,
      @Value("${youchat.push.apns.default-environment:production}") String defaultEnvironment
   ) {
      this(
         objectMapper,
         enabled,
         teamId,
         keyId,
         bundleId,
         parsePrivateKey(privateKeyP8, privateKeyBase64),
         defaultEnvironment
      );
   }

   ApnsSender(
      ObjectMapper objectMapper,
      boolean enabled,
      String teamId,
      String keyId,
      String bundleId,
      PrivateKey privateKey,
      String defaultEnvironment
   ) {
      this.objectMapper = objectMapper;
      this.enabled = enabled;
      this.teamId = teamId == null ? "" : teamId.trim();
      this.keyId = keyId == null ? "" : keyId.trim();
      this.bundleId = bundleId == null || bundleId.isBlank() ? "com.zzh.youchat" : bundleId.trim();
      this.privateKey = privateKey;
      this.defaultEnvironment = normalizeEnvironment(defaultEnvironment);
      this.httpClient = HttpClient.newBuilder()
         .version(HttpClient.Version.HTTP_2)
         .connectTimeout(Duration.ofSeconds(10))
         .build();
   }

   public boolean isConfigured() {
      return this.enabled && !this.teamId.isBlank() && !this.keyId.isBlank() && !this.bundleId.isBlank() && this.privateKey != null;
   }

   public PushResult send(PushDevice device, PushPayload payload) {
      return this.send(device, payload, null);
   }

   public PushResult send(PushDevice device, PushPayload payload, Consumer<String> onEnvironmentAdjusted) {
      if (!this.isConfigured()) {
         return PushResult.NOT_CONFIGURED;
      }
      if (device.getToken() == null || device.getToken().isBlank()) {
         return PushResult.INVALID_TOKEN;
      }

      String primaryEnv = device.getApnsEnvironment() == null || device.getApnsEnvironment().isBlank()
         ? this.defaultEnvironment
         : normalizeEnvironment(device.getApnsEnvironment());
      String alternateEnv = "sandbox".equals(primaryEnv) ? "production" : "sandbox";

      String payloadJson;
      try {
         payloadJson = this.buildPayloadJson(payload);
      } catch (Exception e) {
         log.warn("APNs payload serialization error: {}", e.getMessage());
         return PushResult.ERROR;
      }

      SingleAttempt first = this.sendOnce(device, primaryEnv, payloadJson);
      if (first.result() == PushResult.OK) {
         return PushResult.OK;
      }
      if (first.badDeviceToken()) {
         log.info("APNs BadDeviceToken on {} for device {}, retrying on {}", primaryEnv, device.getDeviceKey(), alternateEnv);
         SingleAttempt retry = this.sendOnce(device, alternateEnv, payloadJson);
         if (retry.result() == PushResult.OK) {
            if (onEnvironmentAdjusted != null) {
               onEnvironmentAdjusted.accept(alternateEnv);
            }
            return PushResult.OK;
         }
         if (retry.badDeviceToken() || retry.result() == PushResult.INVALID_TOKEN) {
            return PushResult.INVALID_TOKEN;
         }
         return retry.result();
      }
      return first.result();
   }

   private SingleAttempt sendOnce(PushDevice device, String environment, String payloadJson) {
      try {
         String host = "sandbox".equals(environment) ? HOST_SANDBOX : HOST_PRODUCTION;
         String jwt = this.getProviderJwt();
         long expiration = Instant.now().getEpochSecond() + 86400L;

         HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(host + "/3/device/" + device.getToken().trim()))
            .version(HttpClient.Version.HTTP_2)
            .timeout(Duration.ofSeconds(15))
            .header("authorization", "bearer " + jwt)
            .header("apns-topic", this.bundleId)
            .header("apns-push-type", "alert")
            .header("apns-priority", "10")
            .header("apns-expiration", String.valueOf(expiration))
            .header("content-type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(payloadJson, StandardCharsets.UTF_8))
            .build();

         HttpResponse<String> response = this.httpClient.send(request, HttpResponse.BodyHandlers.ofString());
         int status = response.statusCode();
         if (status == 200) {
            return new SingleAttempt(PushResult.OK, false);
         }

         String body = response.body() == null ? "" : response.body();
         if (status == 410 || body.contains("Unregistered")) {
            log.info("APNs token unregistered, removing device {} (env={})", device.getDeviceKey(), environment);
            return new SingleAttempt(PushResult.INVALID_TOKEN, false);
         }
         if (status == 400 && body.contains("BadDeviceToken")) {
            return new SingleAttempt(PushResult.INVALID_TOKEN, true);
         }
         if (status == 400 && body.contains("DeviceTokenNotForTopic")) {
            log.warn("APNs DeviceTokenNotForTopic for device {} (topic={})", device.getDeviceKey(), this.bundleId);
            return new SingleAttempt(PushResult.INVALID_TOKEN, false);
         }
         if (status == 403 && body.contains("ExpiredProviderToken")) {
            log.warn("APNs provider JWT expired, clearing cache");
            this.clearJwtCache();
            return new SingleAttempt(PushResult.ERROR, false);
         }
         log.warn("APNs send failed: env={}, status={}, body={}", environment, status, abbreviate(body));
         return new SingleAttempt(PushResult.ERROR, false);
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
         return new SingleAttempt(PushResult.ERROR, false);
      } catch (Exception e) {
         log.warn("APNs send error: env={}, error={}", environment, e.getMessage());
         return new SingleAttempt(PushResult.ERROR, false);
      }
   }

   private String buildPayloadJson(PushPayload payload) throws Exception {
      Map<String, Object> alert = new LinkedHashMap<>();
      alert.put("title", payload.title() == null ? "" : payload.title());
      alert.put("body", payload.body() == null ? "" : payload.body());

      Map<String, Object> aps = new LinkedHashMap<>();
      aps.put("alert", alert);
      aps.put("badge", payload.badge());
      if (payload.sound()) {
         aps.put("sound", "default");
      }
      if (payload.threadId() != null && !payload.threadId().isBlank()) {
         aps.put("thread-id", payload.threadId());
      }
      aps.put("mutable-content", 1);

      Map<String, Object> root = new HashMap<>();
      if (payload.data() != null) {
         root.putAll(payload.data());
      }
      root.put("type", payload.type());
      root.put("aps", aps);
      return this.objectMapper.writeValueAsString(root);
   }

   private synchronized String getProviderJwt() throws Exception {
      long now = Instant.now().getEpochSecond();
      if (this.cachedJwt != null && (now - this.cachedJwtIssuedAt) < JWT_CACHE_SECONDS) {
         return this.cachedJwt;
      }
      String jwt = this.generateProviderJwt(now);
      this.cachedJwt = jwt;
      this.cachedJwtIssuedAt = now;
      return jwt;
   }

   private synchronized void clearJwtCache() {
      this.cachedJwt = null;
      this.cachedJwtIssuedAt = 0L;
   }

   String generateProviderJwt(long iatEpochSeconds) throws Exception {
      Map<String, Object> header = new LinkedHashMap<>();
      header.put("alg", "ES256");
      header.put("kid", this.keyId);

      Map<String, Object> claims = new LinkedHashMap<>();
      claims.put("iss", this.teamId);
      claims.put("iat", iatEpochSeconds);

      String headerB64 = B64_URL.encodeToString(this.objectMapper.writeValueAsBytes(header));
      String claimsB64 = B64_URL.encodeToString(this.objectMapper.writeValueAsBytes(claims));
      String signingInput = headerB64 + "." + claimsB64;

      Signature signer = Signature.getInstance("SHA256withECDSAinP1363Format");
      signer.initSign(this.privateKey);
      signer.update(signingInput.getBytes(StandardCharsets.US_ASCII));
      byte[] signatureBytes = signer.sign();

      return signingInput + "." + B64_URL.encodeToString(signatureBytes);
   }

   private static PrivateKey parsePrivateKey(String rawP8, String rawBase64) {
      try {
         byte[] derBytes = null;
         if (rawP8 != null && !rawP8.isBlank()) {
            String normalized = rawP8.replace("\\n", "\n");
            derBytes = decodePemToDer(normalized);
         } else if (rawBase64 != null && !rawBase64.isBlank()) {
            byte[] decoded = Base64.getMimeDecoder().decode(rawBase64.trim());
            String asText = new String(decoded, StandardCharsets.UTF_8);
            if (asText.contains("BEGIN PRIVATE KEY")) {
               derBytes = decodePemToDer(asText);
            } else {
               derBytes = decoded;
            }
         }
         if (derBytes == null || derBytes.length == 0) {
            return null;
         }
         return KeyFactory.getInstance("EC").generatePrivate(new PKCS8EncodedKeySpec(derBytes));
      } catch (Exception e) {
         log.warn("APNs disabled: invalid EC PKCS#8 private key ({})", e.getMessage());
         return null;
      }
   }

   private static byte[] decodePemToDer(String pem) {
      String stripped = pem
         .replace("-----BEGIN PRIVATE KEY-----", "")
         .replace("-----END PRIVATE KEY-----", "")
         .replaceAll("\\s+", "");
      return Base64.getDecoder().decode(stripped);
   }

   static String normalizeEnvironment(String env) {
      return env != null && "sandbox".equalsIgnoreCase(env.trim()) ? "sandbox" : "production";
   }

   private static String abbreviate(String s) {
      return s.length() > 500 ? s.substring(0, 500) + "..." : s;
   }

   private record SingleAttempt(PushResult result, boolean badDeviceToken) {
   }
}
