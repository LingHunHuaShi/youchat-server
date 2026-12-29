package com.zzh.youchatbackend.common.token;

import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.CacheStore;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import org.jose4j.jwa.AlgorithmConstraints.ConstraintType;
import org.jose4j.jws.JsonWebSignature;
import org.jose4j.jwt.JwtClaims;
import org.jose4j.jwt.consumer.InvalidJwtException;
import org.jose4j.jwt.consumer.JwtConsumer;
import org.jose4j.jwt.consumer.JwtConsumerBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenUtils {
   private static final Logger log = LoggerFactory.getLogger(JwtTokenUtils.class);
   private static final String ISSUER = "youchat-server";
   private static final String TOKEN_TYPE_ACCESS = "access";
   private final RsaKeyProvider rsaKeyProvider;
   private final CacheStore cacheStore;
   private final SecureRandom secureRandom = new SecureRandom();
   @Value("${auth.accessTokenExpireMinutes:1440}")
   private Float accessTokenExpireMinutes;

   public JwtTokenUtils(RsaKeyProvider rsaKeyProvider, CacheStore cacheStore) {
      this.rsaKeyProvider = rsaKeyProvider;
      this.cacheStore = cacheStore;
   }

   public long getAccessTokenExpiresInSeconds() {
      return (long)Math.round(this.accessTokenExpireMinutes * 60.0F);
   }

   public String createAccessToken(String uid) {
      JwtClaims claims = new JwtClaims();
      claims.setIssuer("youchat-server");
      claims.setSubject(uid);
      claims.setClaim("typ", "access");
      claims.setExpirationTimeMinutesInTheFuture(this.accessTokenExpireMinutes);
      claims.setIssuedAtToNow();
      claims.setGeneratedJwtId();
      claims.setNotBeforeMinutesInThePast(1.0F);
      JsonWebSignature jws = new JsonWebSignature();
      jws.setPayload(claims.toJson());
      jws.setKey(this.rsaKeyProvider.getPrivateKey());
      jws.setAlgorithmHeaderValue("RS256");

      try {
         return jws.getCompactSerialization();
      } catch (Exception var5) {
         throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to issue access token", var5);
      }
   }

   public String createToken(String uid) {
      return this.createAccessToken(uid);
   }

   public TokenPrincipal verifyAccessToken(String token) {
      if (token != null && !token.isBlank()) {
         JwtConsumer jwtConsumer = new JwtConsumerBuilder()
            .setRequireExpirationTime()
            .setRequireSubject()
            .setRequireJwtId()
            .setExpectedIssuer("youchat-server")
            .setVerificationKey(this.rsaKeyProvider.getPublicKey())
            .setJwsAlgorithmConstraints(ConstraintType.PERMIT, "RS256")
            .setAllowedClockSkewInSeconds(60)
            .build();

         try {
            JwtClaims claims = jwtConsumer.processToClaims(token);
            String typ = claims.getStringClaimValue("typ");
            if (!"access".equals(typ)) {
               throw new BusinessException(HttpStatus.UNAUTHORIZED, "Invalid token type");
            } else {
               String jti = claims.getJwtId();
               if (this.cacheStore.isTokenBlacklisted(jti)) {
                  throw new BusinessException(HttpStatus.UNAUTHORIZED, "Token has been revoked");
               } else {
                  return new TokenPrincipal(claims.getSubject(), jti, claims.getExpirationTime().getValue());
               }
            }
         } catch (BusinessException var6) {
            throw var6;
         } catch (InvalidJwtException var7) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
         } catch (Exception var8) {
            log.warn("Token verification failed: {}", var8.getMessage());
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Invalid token");
         }
      } else {
         throw new BusinessException(HttpStatus.UNAUTHORIZED, "Missing access token");
      }
   }

   public JwtClaims verifyToken(String token) {
      this.verifyAccessToken(token);

      try {
         JwtConsumer jwtConsumer = new JwtConsumerBuilder()
            .setRequireExpirationTime()
            .setRequireSubject()
            .setExpectedIssuer("youchat-server")
            .setVerificationKey(this.rsaKeyProvider.getPublicKey())
            .setJwsAlgorithmConstraints(ConstraintType.PERMIT, "RS256")
            .setAllowedClockSkewInSeconds(60)
            .build();
         return jwtConsumer.processToClaims(token);
      } catch (Exception var3) {
         throw new BusinessException(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
      }
   }

   public String generateRefreshToken() {
      byte[] bytes = new byte[32];
      this.secureRandom.nextBytes(bytes);
      return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
   }

   public String sha256Hex(String value) {
      try {
         MessageDigest md = MessageDigest.getInstance("SHA-256");
         byte[] digest = md.digest(value.getBytes(StandardCharsets.UTF_8));
         return HexFormat.of().formatHex(digest);
      } catch (Exception var4) {
         throw new IllegalStateException("SHA-256 unavailable", var4);
      }
   }
}
