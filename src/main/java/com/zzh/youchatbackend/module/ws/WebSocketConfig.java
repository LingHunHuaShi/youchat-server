package com.zzh.youchatbackend.module.ws;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
   private final YouChatWebSocketHandler handler;
   private final AuthHandshakeInterceptor authHandshakeInterceptor;

   public WebSocketConfig(YouChatWebSocketHandler handler, AuthHandshakeInterceptor authHandshakeInterceptor) {
      this.handler = handler;
      this.authHandshakeInterceptor = authHandshakeInterceptor;
   }

   @Override
   public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
      registry.addHandler(this.handler, "/ws").addInterceptors(this.authHandshakeInterceptor).setAllowedOriginPatterns("*");
   }
}
