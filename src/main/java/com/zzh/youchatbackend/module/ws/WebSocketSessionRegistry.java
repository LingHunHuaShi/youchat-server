package com.zzh.youchatbackend.module.ws;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

@Service
public class WebSocketSessionRegistry {
   private static final Logger log = LoggerFactory.getLogger(WebSocketSessionRegistry.class);
   private final ConcurrentHashMap<String, Set<WebSocketSession>> userSessions = new ConcurrentHashMap<>();
   private final ObjectMapper objectMapper;

   public WebSocketSessionRegistry(ObjectMapper objectMapper) {
      this.objectMapper = objectMapper;
   }

   public void register(String uid, WebSocketSession session) {
      this.userSessions.computeIfAbsent(uid, k -> ConcurrentHashMap.newKeySet()).add(session);
      log.info("WS registered: uid={}, sessionId={}", uid, session.getId());
   }

   public void unregister(String uid, WebSocketSession session) {
      if (uid != null) {
         Set<WebSocketSession> sessions = this.userSessions.get(uid);
         if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
               this.userSessions.remove(uid, sessions);
            }
         }

         log.info("WS unregistered: uid={}, sessionId={}", uid, session.getId());
      }
   }

   public boolean isOnline(String uid) {
      if (uid == null) {
         return false;
      } else {
         Set<WebSocketSession> sessions = this.userSessions.get(uid);
         return sessions != null && !sessions.isEmpty() ? sessions.stream().anyMatch(WebSocketSession::isOpen) : false;
      }
   }

   public void sendToUser(String uid, WsFrame frame) {
      Set<WebSocketSession> sessions = this.userSessions.get(uid);
      if (sessions != null && !sessions.isEmpty()) {
         String json;
         try {
            json = this.objectMapper.writeValueAsString(frame);
         } catch (Exception var8) {
            log.error("Failed to serialize WS frame: {}", var8.getMessage());
            return;
         }

         TextMessage msg = new TextMessage(json);

         for (WebSocketSession session : sessions) {
            this.sendSafe(session, msg);
         }
      }
   }

   public void sendToSession(WebSocketSession session, WsFrame frame) {
      try {
         this.sendSafe(session, new TextMessage(this.objectMapper.writeValueAsString(frame)));
      } catch (Exception var4) {
         log.error("Failed to send WS frame to session {}: {}", session.getId(), var4.getMessage());
      }
   }

   private void sendSafe(WebSocketSession session, TextMessage message) {
      if (session != null && session.isOpen()) {
         synchronized (session) {
            try {
               if (session.isOpen()) {
                  session.sendMessage(message);
               }
            } catch (IOException var6) {
               log.warn("WS send failed for session {}: {}", session.getId(), var6.getMessage());
            }
         }
      }
   }
}
