package com.zzh.youchatbackend.module.media.store;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Pure-Java AWS Signature Version 4 presigner compatible with S3, Cloudflare R2, MinIO, OSS, and GCS Interop.
 */
public final class AwsSigV4Signer {
   private static final DateTimeFormatter AMZ_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);
   private static final DateTimeFormatter DATE_STAMP_FMT = DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.UTC);

   private AwsSigV4Signer() {
   }

   public static String presignUrl(
      String method,
      String endpoint,
      String region,
      String bucket,
      String objectKey,
      String accessKey,
      String secretKey,
      boolean pathStyle,
      long expiresSeconds,
      Instant now
   ) {
      String cleanEndpoint = endpoint.endsWith("/") ? endpoint.substring(0, endpoint.length() - 1) : endpoint;
      URI baseUri = URI.create(cleanEndpoint);
      String scheme = baseUri.getScheme();
      String portPart = baseUri.getPort() > 0 ? ":" + baseUri.getPort() : "";
      String host;
      String encodedPath;
      if (pathStyle) {
         host = baseUri.getHost() + portPart;
         encodedPath = "/" + encodeSegment(bucket) + "/" + encodePath(objectKey);
      } else {
         host = bucket + "." + baseUri.getHost() + portPart;
         encodedPath = "/" + encodePath(objectKey);
      }

      String amzDate = AMZ_DATE_FMT.format(now);
      String dateStamp = DATE_STAMP_FMT.format(now);
      String credentialScope = dateStamp + "/" + region + "/s3/aws4_request";

      TreeMap<String, String> query = new TreeMap<>();
      query.put("X-Amz-Algorithm", "AWS4-HMAC-SHA256");
      query.put("X-Amz-Credential", accessKey + "/" + credentialScope);
      query.put("X-Amz-Date", amzDate);
      query.put("X-Amz-Expires", String.valueOf(expiresSeconds));
      query.put("X-Amz-SignedHeaders", "host");

      String canonicalQuery = buildCanonicalQuery(query);
      String canonicalHeaders = "host:" + host + "\n";
      String canonicalRequest = String.join(
         "\n",
         method.toUpperCase(),
         encodedPath,
         canonicalQuery,
         canonicalHeaders,
         "host",
         "UNSIGNED-PAYLOAD"
      );

      String stringToSign = String.join(
         "\n",
         "AWS4-HMAC-SHA256",
         amzDate,
         credentialScope,
         sha256Hex(canonicalRequest.getBytes(StandardCharsets.UTF_8))
      );

      byte[] signingKey = deriveSigningKey(secretKey, dateStamp, region, "s3");
      String signature = HexFormat.of().formatHex(hmacSha256(signingKey, stringToSign));

      return scheme + "://" + host + encodedPath + "?" + canonicalQuery + "&X-Amz-Signature=" + signature;
   }

   private static String buildCanonicalQuery(TreeMap<String, String> params) {
      StringBuilder sb = new StringBuilder();
      for (Map.Entry<String, String> entry : params.entrySet()) {
         if (!sb.isEmpty()) {
            sb.append('&');
         }
         sb.append(uriEncode(entry.getKey())).append('=').append(uriEncode(entry.getValue()));
      }
      return sb.toString();
   }

   private static String encodePath(String path) {
      String[] parts = path.split("/");
      StringBuilder sb = new StringBuilder();
      for (String p : parts) {
         if (p.isEmpty()) {
            continue;
         }
         if (!sb.isEmpty()) {
            sb.append('/');
         }
         sb.append(encodeSegment(p));
      }
      return sb.toString();
   }

   private static String encodeSegment(String s) {
      return uriEncode(s);
   }

   private static String uriEncode(String value) {
      return URLEncoder.encode(value, StandardCharsets.UTF_8)
         .replace("+", "%20")
         .replace("*", "%2A")
         .replace("%7E", "~");
   }

   private static byte[] deriveSigningKey(String secretKey, String dateStamp, String region, String service) {
      byte[] kDate = hmacSha256(("AWS4" + secretKey).getBytes(StandardCharsets.UTF_8), dateStamp);
      byte[] kRegion = hmacSha256(kDate, region);
      byte[] kService = hmacSha256(kRegion, service);
      return hmacSha256(kService, "aws4_request");
   }

   private static byte[] hmacSha256(byte[] key, String data) {
      try {
         Mac mac = Mac.getInstance("HmacSHA256");
         mac.init(new SecretKeySpec(key, "HmacSHA256"));
         return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
      } catch (Exception e) {
         throw new IllegalStateException("HMAC-SHA256 failed", e);
      }
   }

   private static String sha256Hex(byte[] bytes) {
      try {
         return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
      } catch (Exception e) {
         throw new IllegalStateException("SHA-256 failed", e);
      }
   }
}
