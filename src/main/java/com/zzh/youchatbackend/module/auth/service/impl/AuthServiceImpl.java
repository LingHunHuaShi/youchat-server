package com.zzh.youchatbackend.module.auth.service.impl;

import com.zzh.youchatbackend.common.entity.enums.GenderEnum;
import com.zzh.youchatbackend.common.entity.enums.PrivacyLevelEnum;
import com.zzh.youchatbackend.common.entity.enums.UserStatusEnum;
import com.zzh.youchatbackend.common.entity.po.UniqueUid;
import com.zzh.youchatbackend.common.entity.po.User;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.CacheStore;
import com.zzh.youchatbackend.common.storage.RefreshTokenRecord;
import com.zzh.youchatbackend.common.storage.RefreshTokenRepository;
import com.zzh.youchatbackend.common.storage.UniqueUidRepository;
import com.zzh.youchatbackend.common.storage.UserRepository;
import com.zzh.youchatbackend.common.token.AuthContext;
import com.zzh.youchatbackend.common.token.JwtTokenUtils;
import com.zzh.youchatbackend.common.token.TokenPrincipal;
import com.zzh.youchatbackend.module.auth.entity.vo.LoginVO;
import com.zzh.youchatbackend.module.auth.entity.vo.RegisterVO;
import com.zzh.youchatbackend.module.auth.entity.vo.UserTokenVO;
import com.zzh.youchatbackend.module.auth.service.AuthService;
import com.zzh.youchatbackend.module.common.entity.vo.UserVO;
import com.zzh.youchatbackend.module.utils.CaptchaGenerator;
import com.zzh.youchatbackend.module.utils.StringUtils;
import com.zzh.youchatbackend.module.ws.WebSocketSessionRegistry;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
   private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);
   private static final int MAX_ROTATED_CACHE_SIZE = 2048;
   private final CacheStore cacheStore;
   private final UserRepository userRepository;
   private final UniqueUidRepository uniqueUidRepository;
   private final RefreshTokenRepository refreshTokenRepository;
   private final PasswordEncoder passwordEncoder;
   private final StringUtils stringUtils;
   private final JwtTokenUtils jwtTokenUtils;
   private final WebSocketSessionRegistry sessionRegistry;
   private final ConcurrentHashMap<String, RotatedTokenCacheEntry> rotatedTokenCache = new ConcurrentHashMap<>();
   @Value("${auth.captchaExpire:300}")
   private long captchaExpireSeconds;
   @Value("${auth.refreshTokenExpireDays:365}")
   private long refreshTokenExpireDays;
   @Value("${auth.refreshGraceSeconds:60}")
   private long refreshGraceSeconds;
   @Value("${auth.rateLimitMaxRequests:20}")
   private int rateLimitMaxRequests;
   @Value("${auth.rateLimitWindowSeconds:60}")
   private long rateLimitWindowSeconds;
   @Value("${admin.email:}")
   private String adminEmails;

   private record RotatedTokenCacheEntry(String uid, UserTokenVO tokenVO, long expiresAtMs) {
   }

   public AuthServiceImpl(
      CacheStore cacheStore,
      UserRepository userRepository,
      UniqueUidRepository uniqueUidRepository,
      RefreshTokenRepository refreshTokenRepository,
      PasswordEncoder passwordEncoder,
      StringUtils stringUtils,
      JwtTokenUtils jwtTokenUtils,
      WebSocketSessionRegistry sessionRegistry
   ) {
      this.cacheStore = cacheStore;
      this.userRepository = userRepository;
      this.uniqueUidRepository = uniqueUidRepository;
      this.refreshTokenRepository = refreshTokenRepository;
      this.passwordEncoder = passwordEncoder;
      this.stringUtils = stringUtils;
      this.jwtTokenUtils = jwtTokenUtils;
      this.sessionRegistry = sessionRegistry;
   }

   @Override
   public Map<String, String> getCaptcha(String clientIp) {
      this.enforceRateLimit("captcha:" + this.safeKey(clientIp), this.rateLimitMaxRequests * 2);
      CaptchaGenerator.GeneratedCaptcha generated = CaptchaGenerator.generate();
      String uuid = UUID.randomUUID().toString();
      this.cacheStore.putCaptcha(uuid, generated.code(), this.captchaExpireSeconds);
      return Map.of("captchaImgUuid", uuid, "captchaImg", generated.dataUri());
   }

   @Override
   public String register(RegisterVO registerVO, String clientIp) {
      this.enforceRateLimit("register:" + this.safeKey(clientIp), this.rateLimitMaxRequests);
      if (!this.cacheStore.consumeCaptcha(registerVO.getCaptchaImgUuid(), registerVO.getCaptchaCode())) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Incorrect or expired captcha code");
      } else {
         String normalizedEmail = registerVO.getEmail().trim().toLowerCase(Locale.ROOT);
         if (this.userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new BusinessException(HttpStatus.CONFLICT, "Email is already registered");
         } else {
            Optional<UniqueUid> uniqueUidOpt = this.uniqueUidRepository.findByEmail(normalizedEmail);
            String uid;
            if (uniqueUidOpt.isPresent()) {
               uid = uniqueUidOpt.get().getUid();
               this.uniqueUidRepository.markInUse(normalizedEmail);
            } else {
               uid = this.stringUtils.getRandomUid();
            }

            User user = User.builder()
               .uid(uid)
               .email(normalizedEmail)
               .password(this.passwordEncoder.encode(registerVO.getPassword()))
               .nickName(registerVO.getNickName().trim())
               .privacyLevel(PrivacyLevelEnum.LEVEL_1)
               .gender(GenderEnum.UNKNOWN)
               .status(UserStatusEnum.OFFLINE)
               .createTime(LocalDateTime.now())
               .build();
            this.userRepository.save(user);
            log.info("Registered new user: uid={}", uid);
            return uid;
         }
      }
   }

   @Override
   public UserTokenVO login(LoginVO loginVO, String clientIp) {
      String normalizedEmail = loginVO.getEmail().trim().toLowerCase(Locale.ROOT);
      this.enforceRateLimit("login:ip:" + this.safeKey(clientIp), this.rateLimitMaxRequests);
      this.enforceRateLimit("login:email:" + normalizedEmail, this.rateLimitMaxRequests);
      if (!this.cacheStore.consumeCaptcha(loginVO.getCaptchaImgUuid(), loginVO.getCaptchaCode())) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Incorrect or expired captcha code");
      } else {
         User user = this.userRepository
            .findByEmail(normalizedEmail)
            .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "Incorrect username or password"));
         if (!this.passwordEncoder.matches(loginVO.getPassword(), user.getPassword())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Incorrect username or password");
         } else if (user.getStatus() == UserStatusEnum.BANNED) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "User is banned");
         } else {
            user.setLastLoginTime(LocalDateTime.now());
            this.userRepository.update(user);
            return this.issueTokens(user, this.normalizeDeviceId(loginVO.getDeviceId()));
         }
      }
   }

   @Override
   public UserTokenVO refresh(String refreshToken, String deviceId) {
      if (refreshToken == null || refreshToken.isBlank()) {
         throw new BusinessException(HttpStatus.UNAUTHORIZED, "Refresh token is required");
      }
      String hash = this.jwtTokenUtils.sha256Hex(refreshToken);
      RefreshTokenRecord record = this.refreshTokenRepository
         .findByTokenHash(hash)
         .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
      long now = System.currentTimeMillis();
      User user = this.userRepository.findByUid(record.getUid()).orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "User not found"));
      if (user.getStatus() == UserStatusEnum.BANNED) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "User is banned");
      }
      if (record.getExpiresAt() > 0L && record.getExpiresAt() < now) {
         throw new BusinessException(HttpStatus.UNAUTHORIZED, "Refresh token expired");
      }
      String reqDeviceId = this.normalizeDeviceId(deviceId);
      String recDeviceId = this.normalizeDeviceId(record.getDeviceId());
      if (reqDeviceId != null && recDeviceId != null && !recDeviceId.equals(reqDeviceId)) {
         throw new BusinessException(HttpStatus.UNAUTHORIZED, "Refresh token device mismatch");
      }
      String effectiveDeviceId = reqDeviceId != null ? reqDeviceId : recDeviceId;
      long graceMs = this.refreshGraceSeconds > 0L ? this.refreshGraceSeconds * 1000L : 0L;
      if (!record.isRevoked()) {
         UserTokenVO issued = this.issueTokens(user, effectiveDeviceId);
         this.refreshTokenRepository.markRotated(hash, now);
         if (graceMs > 0L) {
            this.cacheRotatedToken(hash, user.getUid(), issued, now + graceMs, now);
         }
         return issued;
      } else if (record.getRotatedAt() > 0L && graceMs > 0L && (now - record.getRotatedAt()) <= graceMs) {
         RotatedTokenCacheEntry cached = this.rotatedTokenCache.get(hash);
         if (cached != null && cached.expiresAtMs() >= now) {
            return cached.tokenVO();
         }
         UserTokenVO issued = this.issueTokens(user, effectiveDeviceId);
         this.cacheRotatedToken(hash, user.getUid(), issued, now + graceMs, now);
         return issued;
      } else {
         throw new BusinessException(HttpStatus.UNAUTHORIZED, "Refresh token expired or revoked");
      }
   }

   @Override
   public String logout(String refreshToken) {
      TokenPrincipal principal = AuthContext.require();
      long remainingTtl = Math.max(1L, principal.expiresAtEpochSeconds() - Instant.now().getEpochSecond());
      this.cacheStore.blacklistToken(principal.jti(), remainingTtl);
      this.rotatedTokenCache.entrySet().removeIf(e -> principal.uid().equals(e.getValue().uid()));
      if (refreshToken != null && !refreshToken.isBlank()) {
         this.refreshTokenRepository.revoke(this.jwtTokenUtils.sha256Hex(refreshToken));
      } else {
         this.refreshTokenRepository.revokeAllForUser(principal.uid());
      }

      this.userRepository.findByUid(principal.uid()).ifPresent(user -> {
         user.setLastLogoutTime(System.currentTimeMillis());
         this.userRepository.update(user);
      });
      log.info("Logged out user: uid={}", principal.uid());
      return "Successfully logged out";
   }

   @Override
   public UserVO getCurrentUser() {
      String uid = AuthContext.requireUid();
      User user = this.userRepository.findByUid(uid).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "User not found"));
      return UserVO.of(user, this.sessionRegistry.isOnline(uid));
   }

   private UserTokenVO issueTokens(User user, String deviceId) {
      String accessToken = this.jwtTokenUtils.createAccessToken(user.getUid());
      String refreshToken = this.jwtTokenUtils.generateRefreshToken();
      long now = System.currentTimeMillis();
      long expiresAt = this.refreshTokenExpireDays <= 0L ? 0L : now + this.refreshTokenExpireDays * 24L * 3600L * 1000L;
      this.refreshTokenRepository
         .save(
            RefreshTokenRecord.builder()
               .tokenHash(this.jwtTokenUtils.sha256Hex(refreshToken))
               .uid(user.getUid())
               .expiresAt(expiresAt)
               .revoked(false)
               .createdAt(now)
               .rotatedAt(0L)
               .deviceId(this.normalizeDeviceId(deviceId))
               .build()
         );
      boolean isAdmin = Arrays.stream((this.adminEmails == null ? "" : this.adminEmails).split(","))
         .map(String::trim)
         .filter(s -> !s.isEmpty())
         .anyMatch(a -> a.equalsIgnoreCase(user.getEmail()));
      return UserTokenVO.builder()
         .uid(user.getUid())
         .token(accessToken)
         .refreshToken(refreshToken)
         .expiresIn(this.jwtTokenUtils.getAccessTokenExpiresInSeconds())
         .email(user.getEmail())
         .nickname(user.getNickName())
         .isAdmin(isAdmin)
         .build();
   }

   private void cacheRotatedToken(String hash, String uid, UserTokenVO issued, long expiresAtMs, long nowMs) {
      if (this.rotatedTokenCache.size() > MAX_ROTATED_CACHE_SIZE) {
         this.rotatedTokenCache.entrySet().removeIf(e -> nowMs > e.getValue().expiresAtMs());
      }
      this.rotatedTokenCache.put(hash, new RotatedTokenCacheEntry(uid, issued, expiresAtMs));
   }

   private String normalizeDeviceId(String deviceId) {
      if (deviceId == null) {
         return null;
      }
      String trimmed = deviceId.trim();
      return trimmed.isEmpty() ? null : trimmed;
   }

   private void enforceRateLimit(String key, int limit) {
      if (!this.cacheStore.checkRateLimit(key, Math.max(1, limit), this.rateLimitWindowSeconds)) {
         throw new BusinessException(HttpStatus.TOO_MANY_REQUESTS, "Too many requests, please try again later");
      }
   }

   private String safeKey(String raw) {
      return raw != null && !raw.isBlank() ? raw.trim() : "unknown";
   }
}
