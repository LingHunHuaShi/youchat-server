package com.zzh.youchatbackend.common.aspectj;

import com.zzh.youchatbackend.common.annotation.AuthFilter;
import com.zzh.youchatbackend.common.entity.enums.UserStatusEnum;
import com.zzh.youchatbackend.common.entity.po.User;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.UserRepository;
import com.zzh.youchatbackend.common.token.AuthContext;
import com.zzh.youchatbackend.common.token.JwtTokenUtils;
import com.zzh.youchatbackend.common.token.TokenPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Locale;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class GlobalOperationAspect {
   private static final Logger log = LoggerFactory.getLogger(GlobalOperationAspect.class);
   private final JwtTokenUtils jwtTokenUtils;
   private final Environment env;
   private final UserRepository userRepository;

   public GlobalOperationAspect(JwtTokenUtils jwtTokenUtils, Environment env, UserRepository userRepository) {
      this.jwtTokenUtils = jwtTokenUtils;
      this.env = env;
      this.userRepository = userRepository;
   }

   @Before("@annotation(com.zzh.youchatbackend.common.annotation.AuthFilter)")
   public void authFilter(JoinPoint joinPoint) {
      Method method = ((MethodSignature)joinPoint.getSignature()).getMethod();
      AuthFilter authFilter = method.getAnnotation(AuthFilter.class);
      if (authFilter != null && authFilter.checkLogin()) {
         this.checkLogin(authFilter.checkAdmin());
      }
   }

   private void checkLogin(boolean checkAdmin) {
      ServletRequestAttributes attributes = (ServletRequestAttributes)RequestContextHolder.getRequestAttributes();
      if (attributes == null) {
         throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Missing request context");
      } else {
         HttpServletRequest request = attributes.getRequest();
         String authHeader = request.getHeader("Authorization");
         if (authHeader != null && authHeader.startsWith("Bearer ") && authHeader.length() > 7) {
            String token = authHeader.substring(7).trim();
            TokenPrincipal principal = this.jwtTokenUtils.verifyAccessToken(token);
            AuthContext.set(principal);
            User subjectUser = this.userRepository
               .findByUid(principal.uid())
               .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "User not found"));
            if (subjectUser.getStatus() == UserStatusEnum.BANNED) {
               throw new BusinessException(HttpStatus.FORBIDDEN, "User is banned");
            } else {
               if (checkAdmin) {
                  String adminEmails = this.env.getProperty("admin.email", "");
                  boolean isAdmin = Arrays.stream(adminEmails.split(","))
                     .map(String::trim)
                     .filter(s -> !s.isEmpty())
                     .anyMatch(a -> a.equalsIgnoreCase(subjectUser.getEmail() == null ? "" : subjectUser.getEmail().toLowerCase(Locale.ROOT)));
                  if (!isAdmin) {
                     throw new BusinessException(HttpStatus.FORBIDDEN, "Admin permission required");
                  }
               }
            }
         } else {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Missing or invalid Authorization header");
         }
      }
   }
}
