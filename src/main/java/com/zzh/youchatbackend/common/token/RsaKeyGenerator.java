package com.zzh.youchatbackend.common.token;

import java.io.FileWriter;
import java.io.IOException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class RsaKeyGenerator {
   private static final Logger log = LoggerFactory.getLogger(RsaKeyGenerator.class);

   public void generateAndSaveKeys(String keyPath) throws NoSuchAlgorithmException {
      KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
      keyPairGenerator.initialize(2048);
      KeyPair keyPair = keyPairGenerator.generateKeyPair();
      PublicKey publicKey = keyPair.getPublic();
      PrivateKey privateKey = keyPair.getPrivate();
      String publicKeyPem = Base64.getEncoder().encodeToString(publicKey.getEncoded());
      String privateKeyPem = Base64.getEncoder().encodeToString(privateKey.getEncoded());
      this.saveKeyToFile(publicKeyPem, keyPath + "public-key.pem", "PUBLIC");
      this.saveKeyToFile(privateKeyPem, keyPath + "private-key.pem", "PRIVATE");
   }

   private void saveKeyToFile(String keyPem, String keyPath, String keyType) {
      try (FileWriter fileWriter = new FileWriter(keyPath)) {
         fileWriter.write("-----BEGIN " + keyType + " KEY-----\n");
         fileWriter.write(this.splitIntoLines(keyPem, 64));
         fileWriter.write("-----END " + keyType + " KEY-----\n");
      } catch (IOException var9) {
         log.error(var9.getMessage());
      }
   }

   private String splitIntoLines(String base64String, int lineLength) {
      StringBuilder result = new StringBuilder();
      int index = 0;

      while (index < base64String.length()) {
         result.append(base64String, index, Math.min(index + lineLength, base64String.length())).append("\n");
         index += lineLength;
      }

      return result.toString();
   }
}
