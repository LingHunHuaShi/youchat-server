package com.zzh.youchatbackend.common.token;

import com.zzh.youchatbackend.common.storage.RsaKeyPairRecord;
import com.zzh.youchatbackend.common.storage.SystemConfigRepository;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RsaKeyProvider {
   private static final Logger log = LoggerFactory.getLogger(RsaKeyProvider.class);
   private final SystemConfigRepository systemConfigRepository;
   private final String keyDir;
   private volatile PublicKey publicKey;
   private volatile PrivateKey privateKey;

   public RsaKeyProvider(SystemConfigRepository systemConfigRepository, @Value("${youchat.rsa.key-dir:}") String keyDir) {
      this.systemConfigRepository = systemConfigRepository;
      this.keyDir = keyDir;
   }

   public PublicKey getPublicKey() {
      this.ensureLoaded();
      return this.publicKey;
   }

   public PrivateKey getPrivateKey() {
      this.ensureLoaded();
      return this.privateKey;
   }

   private void ensureLoaded() {
      if (this.publicKey == null || this.privateKey == null) {
         synchronized (this) {
            if (this.publicKey == null || this.privateKey == null) {
               try {
                  RsaKeyPairRecord record = this.loadFromDirIfConfigured();
                  if (record == null) {
                     record = this.systemConfigRepository.getOrCreateRsaKeyPair(this::generateKeyPairRecord);
                  }

                  this.publicKey = this.parsePublicKey(record.getPublicKeyPem());
                  this.privateKey = this.parsePrivateKey(record.getPrivateKeyPem());
                  log.info("JWT RSA keypair initialized successfully");
               } catch (Exception var4) {
                  throw new IllegalStateException("Failed to initialize JWT RSA keypair", var4);
               }
            }
         }
      }
   }

   private RsaKeyPairRecord loadFromDirIfConfigured() throws Exception {
      if (this.keyDir != null && !this.keyDir.isBlank()) {
         Path pubPath = Paths.get(this.keyDir, "public-key.pem");
         Path privPath = Paths.get(this.keyDir, "private-key.pem");
         return Files.exists(pubPath) && Files.exists(privPath)
            ? RsaKeyPairRecord.builder()
               .publicKeyPem(Files.readString(pubPath))
               .privateKeyPem(Files.readString(privPath))
               .updatedAt(System.currentTimeMillis())
               .build()
            : null;
      } else {
         return null;
      }
   }

   private RsaKeyPairRecord generateKeyPairRecord() {
      try {
         KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
         gen.initialize(2048);
         KeyPair kp = gen.generateKeyPair();
         return RsaKeyPairRecord.builder()
            .publicKeyPem(this.toPem(kp.getPublic().getEncoded(), "PUBLIC"))
            .privateKeyPem(this.toPem(kp.getPrivate().getEncoded(), "PRIVATE"))
            .updatedAt(System.currentTimeMillis())
            .build();
      } catch (NoSuchAlgorithmException var3) {
         throw new IllegalStateException("RSA algorithm unavailable", var3);
      }
   }

   private String toPem(byte[] encoded, String type) {
      String b64 = Base64.getMimeEncoder(64, new byte[]{10}).encodeToString(encoded);
      return "-----BEGIN " + type + " KEY-----\n" + b64 + "\n-----END " + type + " KEY-----\n";
   }

   private PrivateKey parsePrivateKey(String key) throws Exception {
      String clean = key.replace("-----BEGIN PRIVATE KEY-----", "").replace("-----END PRIVATE KEY-----", "").replaceAll("\\s", "");
      PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(Base64.getDecoder().decode(clean));
      return KeyFactory.getInstance("RSA").generatePrivate(spec);
   }

   private PublicKey parsePublicKey(String key) throws Exception {
      String clean = key.replace("-----BEGIN PUBLIC KEY-----", "").replace("-----END PUBLIC KEY-----", "").replaceAll("\\s", "");
      X509EncodedKeySpec spec = new X509EncodedKeySpec(Base64.getDecoder().decode(clean));
      return KeyFactory.getInstance("RSA").generatePublic(spec);
   }
}
