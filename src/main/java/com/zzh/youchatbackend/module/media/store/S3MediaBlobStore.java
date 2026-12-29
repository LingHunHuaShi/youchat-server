package com.zzh.youchatbackend.module.media.store;

import com.zzh.youchatbackend.common.exception.BusinessException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnExpression("'${youchat.media.storage-type:${youchat.storage.type:firestore}}' == 's3'")
public class S3MediaBlobStore implements MediaBlobStore {
   private final String endpoint;
   private final String region;
   private final String bucket;
   private final String accessKey;
   private final String secretKey;
   private final boolean pathStyle;
   private final String publicBaseUrl;
   private final HttpClient httpClient;

   public S3MediaBlobStore(
      @Value("${youchat.media.s3.endpoint:}") String endpoint,
      @Value("${youchat.media.s3.region:us-east-1}") String region,
      @Value("${youchat.media.s3.bucket:}") String bucket,
      @Value("${youchat.media.s3.access-key:}") String accessKey,
      @Value("${youchat.media.s3.secret-key:}") String secretKey,
      @Value("${youchat.media.s3.path-style:true}") boolean pathStyle,
      @Value("${youchat.media.s3.public-base-url:}") String publicBaseUrl
   ) {
      this.endpoint = endpoint == null ? "" : endpoint.trim();
      this.region = region == null || region.isBlank() ? "us-east-1" : region.trim();
      this.bucket = bucket == null ? "" : bucket.trim();
      this.accessKey = accessKey == null ? "" : accessKey.trim();
      this.secretKey = secretKey == null ? "" : secretKey.trim();
      this.pathStyle = pathStyle;
      this.publicBaseUrl = publicBaseUrl == null ? "" : publicBaseUrl.trim().replaceAll("/+$", "");
      this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
   }

   @Override
   public String backendName() {
      return "s3";
   }

   @Override
   public boolean supportsDirectObjectStorageUrls() {
      return !this.endpoint.isEmpty() && !this.bucket.isEmpty() && !this.accessKey.isEmpty() && !this.secretKey.isEmpty();
   }

   @Override
   public String presignPutUrl(String key, String contentType, long ttlSeconds) {
      this.requireConfigured();
      return AwsSigV4Signer.presignUrl("PUT", this.endpoint, this.region, this.bucket, key, this.accessKey, this.secretKey, this.pathStyle, ttlSeconds, Instant.now());
   }

   @Override
   public String presignGetUrl(String key, long ttlSeconds) {
      if (!this.publicBaseUrl.isEmpty()) {
         return this.publicBaseUrl + "/" + key;
      }
      this.requireConfigured();
      return AwsSigV4Signer.presignUrl("GET", this.endpoint, this.region, this.bucket, key, this.accessKey, this.secretKey, this.pathStyle, ttlSeconds, Instant.now());
   }

   @Override
   public void putObject(String key, byte[] bytes, String contentType) {
      String url = this.presignPutUrl(key, contentType, 300);
      try {
         HttpRequest req = HttpRequest.newBuilder(URI.create(url))
            .timeout(Duration.ofSeconds(30))
            .header("Content-Type", contentType == null ? "application/octet-stream" : contentType)
            .PUT(HttpRequest.BodyPublishers.ofByteArray(bytes == null ? new byte[0] : bytes))
            .build();
         HttpResponse<Void> res = this.httpClient.send(req, HttpResponse.BodyHandlers.discarding());
         if (res.statusCode() < 200 || res.statusCode() >= 300) {
            throw new BusinessException(HttpStatus.BAD_GATEWAY, "S3 PUT failed with status " + res.statusCode());
         }
      } catch (IOException | InterruptedException e) {
         if (e instanceof InterruptedException) {
            Thread.currentThread().interrupt();
         }
         throw new BusinessException(HttpStatus.BAD_GATEWAY, "S3 PUT error", e);
      }
   }

   @Override
   public Optional<byte[]> getObject(String key) {
      String url = this.presignGetUrl(key, 300);
      try {
         HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(30)).GET().build();
         HttpResponse<byte[]> res = this.httpClient.send(req, HttpResponse.BodyHandlers.ofByteArray());
         if (res.statusCode() == 404) {
            return Optional.empty();
         }
         if (res.statusCode() < 200 || res.statusCode() >= 300) {
            throw new BusinessException(HttpStatus.BAD_GATEWAY, "S3 GET failed with status " + res.statusCode());
         }
         return Optional.of(res.body());
      } catch (IOException | InterruptedException e) {
         if (e instanceof InterruptedException) {
            Thread.currentThread().interrupt();
         }
         throw new BusinessException(HttpStatus.BAD_GATEWAY, "S3 GET error", e);
      }
   }

   @Override
   public boolean exists(String key) {
      this.requireConfigured();
      String url = AwsSigV4Signer.presignUrl("HEAD", this.endpoint, this.region, this.bucket, key, this.accessKey, this.secretKey, this.pathStyle, 60, Instant.now());
      try {
         HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10)).method("HEAD", HttpRequest.BodyPublishers.noBody()).build();
         HttpResponse<Void> res = this.httpClient.send(req, HttpResponse.BodyHandlers.discarding());
         return res.statusCode() >= 200 && res.statusCode() < 300;
      } catch (IOException | InterruptedException e) {
         if (e instanceof InterruptedException) {
            Thread.currentThread().interrupt();
         }
         return false;
      }
   }

   @Override
   public void deleteObject(String key) {
      this.requireConfigured();
      String url = AwsSigV4Signer.presignUrl("DELETE", this.endpoint, this.region, this.bucket, key, this.accessKey, this.secretKey, this.pathStyle, 60, Instant.now());
      try {
         HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10)).DELETE().build();
         this.httpClient.send(req, HttpResponse.BodyHandlers.discarding());
      } catch (IOException | InterruptedException ignored) {
         if (ignored instanceof InterruptedException) {
            Thread.currentThread().interrupt();
         }
      }
   }

   private void requireConfigured() {
      if (!this.supportsDirectObjectStorageUrls()) {
         throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "S3 media storage is not fully configured");
      }
   }
}
