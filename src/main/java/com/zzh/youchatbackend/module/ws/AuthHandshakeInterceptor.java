package com.zzh.youchatbackend.module.ws;

import com.zzh.youchatbackend.common.entity.enums.UserStatusEnum;
import com.zzh.youchatbackend.common.entity.po.User;
import com.zzh.youchatbackend.common.storage.UserRepository;
import com.zzh.youchatbackend.common.token.JwtTokenUtils;
import com.zzh.youchatbackend.common.token.TokenPrincipal;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class AuthHandshakeInterceptor implements HandshakeInterceptor {
   private static final Logger log = LoggerFactory.getLogger(AuthHandshakeInterceptor.class);
   public static final String ATTR_UID = "uid";
   public static final String ATTR_JTI = "jti";
   private final JwtTokenUtils jwtTokenUtils;
   private final UserRepository userRepository;

   public AuthHandshakeInterceptor(JwtTokenUtils jwtTokenUtils, UserRepository userRepository) {
      this.jwtTokenUtils = jwtTokenUtils;
      this.userRepository = userRepository;
   }

   @Override
   public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) {
      String token = this.extractToken(request);
      if (token != null && !token.isBlank()) {
         try {
            TokenPrincipal principal = this.jwtTokenUtils.verifyAccessToken(token);
            User user = this.userRepository.findByUid(principal.uid()).orElse(null);
            if (user != null && user.getStatus() != UserStatusEnum.BANNED) {
               attributes.put("uid", principal.uid());
               attributes.put("jti", principal.jti());
               return true;
            } else {
               response.setStatusCode(HttpStatus.UNAUTHORIZED);
               return false;
            }
         } catch (Exception var8) {
            log.warn("WS handshake rejected: {}", var8.getMessage());
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
         }
      } else {
         response.setStatusCode(HttpStatus.UNAUTHORIZED);
         return false;
      }
   }

   @Override
   public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception) {
   }

   private String extractToken(ServerHttpRequest request) {
      String authHeader = request.getHeaders().getFirst("Authorization");
      return authHeader != null && authHeader.startsWith("Bearer ") && authHeader.length() > 7
         ? authHeader.substring(7).trim()
         : UriComponentsBuilder.fromUri(request.getURI()).build().getQueryParams().getFirst("token");
   }
}
