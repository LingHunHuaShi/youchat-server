package com.zzh.youchatbackend.module.auth.controller;

import com.zzh.youchatbackend.common.annotation.AuthFilter;
import com.zzh.youchatbackend.common.entity.vo.ResponseVO;
import com.zzh.youchatbackend.module.auth.entity.vo.LoginVO;
import com.zzh.youchatbackend.module.auth.entity.vo.LogoutRequest;
import com.zzh.youchatbackend.module.auth.entity.vo.RefreshRequest;
import com.zzh.youchatbackend.module.auth.entity.vo.RegisterVO;
import com.zzh.youchatbackend.module.auth.entity.vo.UserTokenVO;
import com.zzh.youchatbackend.module.auth.service.AuthService;
import com.zzh.youchatbackend.module.common.entity.vo.UserVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/auth"})
@Validated
public class AuthController {
   private static final Logger log = LoggerFactory.getLogger(AuthController.class);
   private final AuthService authService;

   public AuthController(AuthService authService) {
      this.authService = authService;
   }

   @GetMapping({"/captcha"})
   public ResponseEntity<ResponseVO<Map<String, String>>> getCaptcha(HttpServletRequest request) {
      return ResponseEntity.ok(ResponseVO.success(this.authService.getCaptcha(this.clientIp(request))));
   }

   @PostMapping({"/register"})
   public ResponseEntity<ResponseVO<String>> register(@Valid @RequestBody RegisterVO registerVO, HttpServletRequest request) {
      return ResponseEntity.ok(ResponseVO.success(this.authService.register(registerVO, this.clientIp(request))));
   }

   @PostMapping({"/login"})
   public ResponseEntity<ResponseVO<UserTokenVO>> login(@Valid @RequestBody LoginVO loginVO, HttpServletRequest request) {
      return ResponseEntity.ok(ResponseVO.success(this.authService.login(loginVO, this.clientIp(request))));
   }

   @PostMapping({"/refresh"})
   public ResponseEntity<ResponseVO<UserTokenVO>> refresh(@Valid @RequestBody RefreshRequest refreshRequest) {
      return ResponseEntity.ok(ResponseVO.success(this.authService.refresh(refreshRequest.getRefreshToken(), refreshRequest.getDeviceId())));
   }

   @PostMapping({"/logout"})
   @AuthFilter
   public ResponseEntity<ResponseVO<String>> logout(@RequestBody(required = false) LogoutRequest logoutRequest) {
      String rt = logoutRequest == null ? null : logoutRequest.getRefreshToken();
      return ResponseEntity.ok(ResponseVO.success(this.authService.logout(rt)));
   }

   @GetMapping({"/me"})
   @AuthFilter
   public ResponseEntity<ResponseVO<UserVO>> me() {
      return ResponseEntity.ok(ResponseVO.success(this.authService.getCurrentUser()));
   }

   private String clientIp(HttpServletRequest request) {
      String forwarded = request.getHeader("X-Forwarded-For");
      return forwarded != null && !forwarded.isBlank() ? forwarded.split(",")[0].trim() : request.getRemoteAddr();
   }
}
