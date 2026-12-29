package com.zzh.youchatbackend;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zzh.youchatbackend.common.entity.enums.PrivacyLevelEnum;
import com.zzh.youchatbackend.common.entity.po.User;
import com.zzh.youchatbackend.common.storage.UserRepository;
import com.zzh.youchatbackend.common.token.JwtTokenUtils;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
   "youchat.storage.type=memory",
   "youchat.cache.type=memory",
   "youchat.media.storage-type=memory",
   "youchat.push.fcm.enabled=false",
   "youchat.push.apns.enabled=false"
})
class P2IntegrationWebSocketTest {

   @LocalServerPort
   private int port;

   @Autowired
   private UserRepository userRepository;

   @Autowired
   private JwtTokenUtils jwtTokenUtils;

   @Autowired
   private ObjectMapper objectMapper;

   private final HttpClient http = HttpClient.newHttpClient();

   @Test
   void fullHttpAndWebSocketFlow() throws Exception {
      userRepository.save(User.builder().uid("int_u1").email("int1@test.com").nickName("Alice").password("x").privacyLevel(PrivacyLevelEnum.LEVEL_0).build());
      userRepository.save(User.builder().uid("int_u2").email("int2@test.com").nickName("Bob").password("x").privacyLevel(PrivacyLevelEnum.LEVEL_0).build());

      String token1 = jwtTokenUtils.createAccessToken("int_u1");
      String token2 = jwtTokenUtils.createAccessToken("int_u2");
      String base = "http://127.0.0.1:" + port + "/api";

      // Health includes mediaStorage
      HttpResponse<String> health = http.send(HttpRequest.newBuilder(URI.create(base + "/health")).GET().build(), HttpResponse.BodyHandlers.ofString());
      assertEquals(200, health.statusCode());
      assertTrue(health.body().contains("\"mediaStorage\":\"memory\""));

      // Connect two WebSockets
      BlockingQueue<JsonNode> q1 = new LinkedBlockingQueue<>();
      BlockingQueue<JsonNode> q2 = new LinkedBlockingQueue<>();
      WebSocket ws1 = connectWs(token1, q1);
      WebSocket ws2 = connectWs(token2, q2);
      assertEquals("CONNECTED", q1.poll(5, TimeUnit.SECONDS).path("type").asText());
      assertEquals("CONNECTED", q2.poll(5, TimeUnit.SECONDS).path("type").asText());

      // Auto-accept friend + create direct conversation
      postJson(base + "/contacts/apply", token1, Map.of("targetUid", "int_u2", "applyInfo", "hi"));
      JsonNode convData = postJson(base + "/conversations/direct", token1, Map.of("peerUid", "int_u2"));
      String directCid = convData.path("data").path("conversationId").asText();
      assertFalse(directCid.isBlank());

      // WS TYPING event relayed to peer
      ws1.sendText(objectMapper.writeValueAsString(Map.of(
         "type", "TYPING",
         "payload", Map.of("conversationId", directCid, "typing", true)
      )), true).join();
      JsonNode typingEvt = awaitFrame(q2, "TYPING");
      assertEquals("int_u1", typingEvt.path("payload").path("uid").asText());
      assertTrue(typingEvt.path("payload").path("typing").asBoolean());

      // WS SEND_MESSAGE -> ACK + peer receives NEW_MESSAGE
      ws1.sendText(objectMapper.writeValueAsString(Map.of(
         "type", "SEND_MESSAGE",
         "requestId", "req_1",
         "payload", Map.of("conversationId", directCid, "clientMsgId", "cm_1", "content", "Hello WS!", "msgType", "TEXT")
      )), true).join();
      JsonNode ack = awaitFrame(q1, "MESSAGE_ACK");
      String msgId = ack.path("payload").path("msgId").asText();
      long seq = ack.path("payload").path("seq").asLong();
      assertEquals(1L, seq);
      JsonNode recv = awaitFrame(q2, "NEW_MESSAGE");
      assertEquals("Hello WS!", recv.path("payload").path("content").asText());

      // WS READ_RECEIPT -> sender receives READ_RECEIPT
      ws2.sendText(objectMapper.writeValueAsString(Map.of(
         "type", "READ_RECEIPT",
         "payload", Map.of("conversationId", directCid, "readSeq", seq)
      )), true).join();
      JsonNode rr = awaitFrame(q1, "READ_RECEIPT");
      assertEquals(seq, rr.path("payload").path("readSeq").asLong());

      // Presign -> Direct PUT -> Complete -> Range GET
      byte[] payloadBytes = "0123456789ABCDEF".getBytes();
      JsonNode presign = postJson(base + "/media/presign", token1, Map.of(
         "kind", "FILE", "fileName", "hello.txt", "mimeType", "text/plain", "sizeBytes", payloadBytes.length
      ));
      String mediaId = presign.path("data").path("mediaId").asText();
      String uploadUrl = presign.path("data").path("uploadUrl").asText();
      HttpResponse<String> putRes = http.send(HttpRequest.newBuilder(URI.create(uploadUrl))
         .header("Content-Type", "text/plain")
         .PUT(HttpRequest.BodyPublishers.ofByteArray(payloadBytes)).build(), HttpResponse.BodyHandlers.ofString());
      assertEquals(200, putRes.statusCode());
      JsonNode complete = postJson(base + "/media/" + mediaId + "/complete", token1, Map.of());
      String downloadUrl = complete.path("data").path("downloadUrl").asText();
      HttpResponse<byte[]> rangeRes = http.send(HttpRequest.newBuilder(URI.create(downloadUrl))
         .header("Range", "bytes=0-3").GET().build(), HttpResponse.BodyHandlers.ofByteArray());
      assertEquals(206, rangeRes.statusCode());
      assertEquals("0123", new String(rangeRes.body()));

      // Group create via REST + send media message via REST
      JsonNode grp = postJson(base + "/groups", token1, Map.of(
         "groupName", "Integration Group", "memberUids", List.of("int_u2")
      ));
      String gid = grp.path("data").path("gid").asText();
      String groupCid = grp.path("data").path("conversationId").asText();
      assertFalse(gid.isBlank());

      JsonNode mediaMsg = postJson(base + "/conversations/" + groupCid + "/messages", token1, Map.of(
         "clientMsgId", "cm_file_1", "msgType", "FILE", "mediaId", mediaId
      ));
      assertEquals("FILE", mediaMsg.path("data").path("msgType").asText());
      assertEquals("hello.txt", mediaMsg.path("data").path("fileName").asText());

      // Recall message via REST -> peer receives MESSAGE_RECALLED
      postJson(base + "/conversations/" + directCid + "/messages/" + msgId + "/recall", token1, Map.of());
      JsonNode recalledEvt = awaitFrame(q2, "MESSAGE_RECALLED");
      assertEquals(msgId, recalledEvt.path("payload").path("msgId").asText());

      ws1.sendClose(WebSocket.NORMAL_CLOSURE, "done");
      ws2.sendClose(WebSocket.NORMAL_CLOSURE, "done");
   }

   private WebSocket connectWs(String token, BlockingQueue<JsonNode> queue) throws Exception {
      StringBuilder buf = new StringBuilder();
      return http.newWebSocketBuilder()
         .header("Authorization", "Bearer " + token)
         .buildAsync(URI.create("ws://127.0.0.1:" + port + "/api/ws"), new WebSocket.Listener() {
            @Override
            public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
               buf.append(data);
               if (last) {
                  try {
                     queue.add(objectMapper.readTree(buf.toString()));
                  } catch (Exception ignored) {
                  }
                  buf.setLength(0);
               }
               return WebSocket.Listener.super.onText(webSocket, data, last);
            }
         }).join();
   }

   private JsonNode awaitFrame(BlockingQueue<JsonNode> queue, String expectedType) throws Exception {
      long deadline = System.currentTimeMillis() + 5000L;
      while (System.currentTimeMillis() < deadline) {
         JsonNode node = queue.poll(500, TimeUnit.MILLISECONDS);
         if (node != null && expectedType.equals(node.path("type").asText())) {
            return node;
         }
      }
      fail("Timed out waiting for WS frame type: " + expectedType);
      return null;
   }

   private JsonNode postJson(String url, String token, Object body) throws Exception {
      HttpResponse<String> res = http.send(HttpRequest.newBuilder(URI.create(url))
         .header("Authorization", "Bearer " + token)
         .header("Content-Type", "application/json")
         .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
         .build(), HttpResponse.BodyHandlers.ofString());
      assertTrue(res.statusCode() >= 200 && res.statusCode() < 300, "POST " + url + " failed: " + res.statusCode() + " " + res.body());
      return objectMapper.readTree(res.body());
   }
}
