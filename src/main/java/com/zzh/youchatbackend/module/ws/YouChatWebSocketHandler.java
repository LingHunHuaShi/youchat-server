package com.zzh.youchatbackend.module.ws;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.module.chat.entity.po.ChatMessage;
import com.zzh.youchatbackend.module.chat.service.ChatService;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class YouChatWebSocketHandler extends TextWebSocketHandler {
   private static final Logger log = LoggerFactory.getLogger(YouChatWebSocketHandler.class);
   private final WebSocketSessionRegistry registry;
   private final ChatService chatService;
   private final ObjectMapper objectMapper;

   public YouChatWebSocketHandler(WebSocketSessionRegistry registry, ChatService chatService, ObjectMapper objectMapper) {
      this.registry = registry;
      this.chatService = chatService;
      this.objectMapper = objectMapper;
   }

   @Override
   public void afterConnectionEstablished(WebSocketSession session) {
      String uid = (String)session.getAttributes().get("uid");
      if (uid != null) {
         this.registry.register(uid, session);
         this.registry
            .sendToSession(session, WsFrame.builder().type("CONNECTED").payload(Map.of("uid", uid, "serverTime", System.currentTimeMillis())).build());
      }
   }

   @Override
   protected void handleTextMessage(WebSocketSession session, TextMessage message) {
      String uid = (String)session.getAttributes().get("uid");
      if (uid != null) {
         String requestId = null;

         try {
            JsonNode root = this.objectMapper.readTree(message.getPayload());
            String type = root.path("type").asText("");
            requestId = root.hasNonNull("requestId") ? root.get("requestId").asText() : null;
            JsonNode payload = root.path("payload");
            switch (type) {
               case "PING":
                  this.registry
                     .sendToSession(
                        session, WsFrame.builder().type("PONG").requestId(requestId).payload(Map.of("serverTime", System.currentTimeMillis())).build()
                     );
                  break;
               case "SEND_MESSAGE": {
                  String conversationId = payload.path("conversationId").asText("");
                  String clientMsgId = payload.path("clientMsgId").asText("");
                  String content = payload.path("content").asText("");
                  String msgType = payload.path("msgType").asText("TEXT");
                  ChatMessage saved = this.chatService.sendDirectMessage(uid, conversationId, clientMsgId, content, msgType);
                  this.registry.sendToSession(session, WsFrame.builder().type("MESSAGE_ACK").requestId(requestId).payload(saved).build());
                  break;
               }
               case "READ_RECEIPT": {
                  String conversationId = payload.path("conversationId").asText("");
                  long readSeq = payload.path("readSeq").asLong(0L);
                  this.chatService.markRead(uid, conversationId, readSeq);
                  break;
               }
               default:
                  this.registry
                     .sendToSession(
                        session, WsFrame.builder().type("ERROR").requestId(requestId).payload(Map.of("message", "Unknown frame type: " + type)).build()
                     );
            }
         } catch (BusinessException var15) {
            this.registry
               .sendToSession(
                  session,
                  WsFrame.builder()
                     .type("ERROR")
                     .requestId(requestId)
                     .payload(Map.of("code", var15.getStatus().value(), "message", var15.getMessage()))
                     .build()
               );
         } catch (Exception var16) {
            log.warn("Failed to process WS frame for uid={}: {}", uid, var16.getMessage());
            this.registry
               .sendToSession(session, WsFrame.builder().type("ERROR").requestId(requestId).payload(Map.of("message", "Invalid message payload")).build());
         }
      }
   }

   @Override
   public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
      String uid = (String)session.getAttributes().get("uid");
      this.registry.unregister(uid, session);
   }

   @Override
   public void handleTransportError(WebSocketSession session, Throwable exception) {
      String uid = (String)session.getAttributes().get("uid");
      log.warn("WS transport error for uid={}, session={}: {}", uid, session.getId(), exception.getMessage());
      this.registry.unregister(uid, session);
   }
}
