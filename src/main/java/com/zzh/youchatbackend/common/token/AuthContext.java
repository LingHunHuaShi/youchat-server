package com.zzh.youchatbackend.common.token;

import com.zzh.youchatbackend.common.exception.BusinessException;
import org.springframework.http.HttpStatus;

public final class AuthContext {
   private static final ThreadLocal<TokenPrincipal> CURRENT = new ThreadLocal<>();

   private AuthContext() {
   }

   public static void set(TokenPrincipal principal) {
      CURRENT.set(principal);
   }

   public static TokenPrincipal get() {
      return CURRENT.get();
   }

   public static TokenPrincipal require() {
      TokenPrincipal p = CURRENT.get();
      if (p != null && p.uid() != null && !p.uid().isBlank()) {
         return p;
      } else {
         throw new BusinessException(HttpStatus.UNAUTHORIZED, "Authentication required");
      }
   }

   public static String requireUid() {
      return require().uid();
   }

   public static void clear() {
      CURRENT.remove();
   }
}
