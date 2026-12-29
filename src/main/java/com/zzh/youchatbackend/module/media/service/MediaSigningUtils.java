package com.zzh.youchatbackend.module.media.service;

import com.zzh.youchatbackend.common.token.RsaKeyProvider;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class MediaSigningUtils {
   private final byte[] secret;

   public MediaSigningUtils(
      @Value("${youchat.media.signing-secret:}") String configuredSecret,
      RsaKeyProvider rsaKeyProvider
   ) {
      String seed;
      if (configuredSecret != null && !configuredSecret.isBlank()) {
         seed = configuredSecret.trim();
      } else {
         String pubPem = rsaKeyProvider.getPublicKey() == null ? "youchat-media" : Base64.getEncoder().encodeToString(rsaKeyProvider.getPublicKey().getEncoded());
         seed = "youchat-media-signing:" + pubPem;
      }
      this.secret = sha256(seed.getBytes(StandardCharsets.UTF_8));
   }

   public String signUpload(String mediaId, String variant, long expiresAtEpochSec) {
      return this.sign("PUT:" + mediaId + ":" + variant + ":" + expiresAtEpochSec);
   }

   public boolean verifyUpload(String mediaId, String variant, long expiresAtEpochSec, String sig) {
      if (sig == null || expiresAtEpochSec < System.currentTimeMillis() / 1000L) {
         return false;
      }
      return constantTimeEquals(this.signUpload(mediaId, variant, expiresAtEpochSec), sig);
   }

   public String signDownload(String mediaId, String variant, long expiresAtEpochSec) {
      return this.sign("GET:" + mediaId + ":" + variant + ":" + expiresAtEpochSec);
   }

   public boolean verifyDownload(String mediaId, String variant, long expiresAtEpochSec, String sig) {
      if (sig == null || expiresAtEpochSec < System.currentTimeMillis() / 1000L) {
         return false;
      }
      return constantTimeEquals(this.signDownload(mediaId, variant, expiresAtEpochSec), sig);
   }

   private String sign(String message) {
      try {
         Mac mac = Mac.getInstance("HmacSHA256");
         mac.init(new SecretKeySpec(this.secret, "HmacSHA256"));
         byte[] digest = mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
         return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
      } catch (Exception e) {
         throw new IllegalStateException("Failed to sign media URL", e);
      }
   }

   private static byte[] sha256(byte[] input) {
      try {
         return MessageDigest.getInstance("SHA-256").digest(input);
      } catch (Exception e) {
         throw new IllegalStateException("SHA-256 unavailable", e);
      }
   }

   private static boolean constantTimeEquals(String a, String b) {
      if (a == null || b == null) {
         return false;
      }
      return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
   }
}
