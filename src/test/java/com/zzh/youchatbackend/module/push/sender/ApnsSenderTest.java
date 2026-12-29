package com.zzh.youchatbackend.module.push.sender;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.security.spec.ECGenParameterSpec;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class ApnsSenderTest {

   private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

   @Test
   void apnsSenderGeneratesValidEs256Jwt() throws Exception {
      KeyPairGenerator kpg = KeyPairGenerator.getInstance("EC");
      kpg.initialize(new ECGenParameterSpec("secp256r1"));
      KeyPair kp = kpg.generateKeyPair();

      String p8Pem = "-----BEGIN PRIVATE KEY-----\n"
         + Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.UTF_8)).encodeToString(kp.getPrivate().getEncoded())
         + "\n-----END PRIVATE KEY-----";
      String p8Base64 = Base64.getEncoder().encodeToString(p8Pem.getBytes(StandardCharsets.UTF_8));

      ApnsSender sender = new ApnsSender(
         OBJECT_MAPPER,
         true,
         "TEAM123456",
         "KEY9876543",
         "com.zzh.youchat",
         "",
         p8Base64,
         "sandbox"
      );
      assertTrue(sender.isConfigured());

      String jwt = sender.generateProviderJwt(1700000000L);
      String[] parts = jwt.split("\\.");
      assertEquals(3, parts.length);

      JsonNode header = OBJECT_MAPPER.readTree(Base64.getUrlDecoder().decode(parts[0]));
      JsonNode claims = OBJECT_MAPPER.readTree(Base64.getUrlDecoder().decode(parts[1]));
      assertEquals("ES256", header.get("alg").asText());
      assertEquals("KEY9876543", header.get("kid").asText());
      assertEquals("TEAM123456", claims.get("iss").asText());
      assertEquals(1700000000L, claims.get("iat").asLong());

      Signature verifier = Signature.getInstance("SHA256withECDSAinP1363Format");
      verifier.initVerify(kp.getPublic());
      verifier.update((parts[0] + "." + parts[1]).getBytes(StandardCharsets.US_ASCII));
      assertTrue(verifier.verify(Base64.getUrlDecoder().decode(parts[2])));
   }
}
