package com.zzh.youchatbackend;

import static org.junit.jupiter.api.Assertions.*;

import com.zzh.youchatbackend.common.entity.enums.PrivacyLevelEnum;
import com.zzh.youchatbackend.common.entity.enums.UserStatusEnum;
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
import com.zzh.youchatbackend.module.auth.entity.vo.UserTokenVO;
import com.zzh.youchatbackend.module.auth.service.AuthService;
import com.zzh.youchatbackend.module.auth.service.impl.AuthServiceImpl;
import com.zzh.youchatbackend.module.common.entity.vo.ChangePasswordRequest;
import com.zzh.youchatbackend.module.common.service.UserService;
import com.zzh.youchatbackend.module.utils.StringUtils;
import com.zzh.youchatbackend.module.ws.WebSocketSessionRegistry;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.util.ReflectionTestUtils;

@SpringBootTest
@TestPropertySource(properties = {
   "youchat.storage.type=memory",
   "youchat.cache.type=memory",
   "youchat.media.storage-type=memory",
   "youchat.push.fcm.enabled=false",
   "youchat.push.apns.enabled=false"
})
class AuthTokenLifecycleTest {

   @Autowired
   private AuthService authService;

   @Autowired
   private UserService userService;

   @Autowired
   private UserRepository userRepository;

   @Autowired
   private UniqueUidRepository uniqueUidRepository;

   @Autowired
   private RefreshTokenRepository refreshTokenRepository;

   @Autowired
   private CacheStore cacheStore;

   @Autowired
   private JwtTokenUtils jwtTokenUtils;

   @Autowired
   private PasswordEncoder passwordEncoder;

   @Autowired
   private StringUtils stringUtils;

   @Autowired
   private WebSocketSessionRegistry sessionRegistry;

   @AfterEach
   void tearDown() {
      AuthContext.clear();
   }

   private User createUser(String rawPassword) {
      String uid = "auth_" + UUID.randomUUID().toString().substring(0, 8);
      String email = uid + "@test.com";
      User user = User.builder()
         .uid(uid)
         .email(email)
         .nickName("Tester")
         .password(passwordEncoder.encode(rawPassword))
         .privacyLevel(PrivacyLevelEnum.LEVEL_0)
         .status(UserStatusEnum.OFFLINE)
         .build();
      return userRepository.save(user);
   }

   private UserTokenVO loginWithDevice(AuthService svc, String email, String rawPassword, String deviceId) {
      String capUuid = "cap-" + UUID.randomUUID();
      cacheStore.putCaptcha(capUuid, "ABCDE", 300);
      return svc.login(
         LoginVO.builder()
            .email(email)
            .password(rawPassword)
            .captchaImgUuid(capUuid)
            .captchaCode("ABCDE")
            .deviceId(deviceId)
            .build(),
         "127.0.0.1"
      );
   }

   @Test
   void loginIssues24hAccessTokenAnd365DaySlidingRefreshTokenBoundToDevice() {
      User user = createUser("Pass1234!");
      long before = System.currentTimeMillis();
      UserTokenVO tokens = loginWithDevice(authService, user.getEmail(), "Pass1234!", "device-1");

      assertEquals(86_400L, tokens.getExpiresIn());
      assertNotNull(tokens.getToken());
      assertNotNull(tokens.getRefreshToken());

      TokenPrincipal principal = jwtTokenUtils.verifyAccessToken(tokens.getToken());
      assertEquals(user.getUid(), principal.uid());

      String hash = jwtTokenUtils.sha256Hex(tokens.getRefreshToken());
      RefreshTokenRecord record = refreshTokenRepository.findByTokenHash(hash).orElseThrow();
      assertEquals("device-1", record.getDeviceId());
      assertFalse(record.isRevoked());
      assertEquals(0L, record.getRotatedAt());
      long expectedMin = before + 364L * 24L * 3600L * 1000L;
      assertTrue(record.getExpiresAt() >= expectedMin, "Expected ~365d expiry, got " + record.getExpiresAt());
   }

   @Test
   void refreshRotatesExtendsSlidingExpiryAndPreservesDeviceId() {
      User user = createUser("Pass1234!");
      UserTokenVO login = loginWithDevice(authService, user.getEmail(), "Pass1234!", "device-A");
      String oldHash = jwtTokenUtils.sha256Hex(login.getRefreshToken());

      // Backdate old expiry to prove refresh extends sliding window back to ~365 days
      RefreshTokenRecord oldRec = refreshTokenRepository.findByTokenHash(oldHash).orElseThrow();
      oldRec.setExpiresAt(System.currentTimeMillis() + 10_000L);
      refreshTokenRepository.save(oldRec);

      UserTokenVO refreshed = authService.refresh(login.getRefreshToken(), "device-A");
      assertNotEquals(login.getRefreshToken(), refreshed.getRefreshToken());
      assertEquals(86_400L, refreshed.getExpiresIn());

      RefreshTokenRecord rotatedOld = refreshTokenRepository.findByTokenHash(oldHash).orElseThrow();
      assertTrue(rotatedOld.isRevoked());
      assertTrue(rotatedOld.getRotatedAt() > 0L);

      RefreshTokenRecord newRec = refreshTokenRepository.findByTokenHash(jwtTokenUtils.sha256Hex(refreshed.getRefreshToken())).orElseThrow();
      assertEquals("device-A", newRec.getDeviceId());
      assertFalse(newRec.isRevoked());
      assertTrue(newRec.getExpiresAt() > System.currentTimeMillis() + 364L * 24L * 3600L * 1000L);
   }

   @Test
   void refreshGraceWindowAllowsIdempotentRetryAndRejectsAfterExpiry() {
      User user = createUser("Pass1234!");
      UserTokenVO login = loginWithDevice(authService, user.getEmail(), "Pass1234!", "device-G");
      String oldHash = jwtTokenUtils.sha256Hex(login.getRefreshToken());

      UserTokenVO first = authService.refresh(login.getRefreshToken(), "device-G");
      UserTokenVO retry = authService.refresh(login.getRefreshToken(), "device-G");

      assertEquals(first.getToken(), retry.getToken());
      assertEquals(first.getRefreshToken(), retry.getRefreshToken());

      // Expire the grace window (> 60s)
      RefreshTokenRecord rec = refreshTokenRepository.findByTokenHash(oldHash).orElseThrow();
      rec.setRotatedAt(System.currentTimeMillis() - 61_000L);
      refreshTokenRepository.save(rec);

      BusinessException ex = assertThrows(
         BusinessException.class,
         () -> authService.refresh(login.getRefreshToken(), "device-G")
      );
      assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
   }

   @Test
   void explicitLogoutKillsGraceWindowImmediately() {
      User user = createUser("Pass1234!");
      UserTokenVO login = loginWithDevice(authService, user.getEmail(), "Pass1234!", "device-L");
      String oldHash = jwtTokenUtils.sha256Hex(login.getRefreshToken());

      // Rotate once so grace window is active
      UserTokenVO rotated = authService.refresh(login.getRefreshToken(), "device-L");
      TokenPrincipal principal = jwtTokenUtils.verifyAccessToken(rotated.getToken());
      AuthContext.set(principal);
      authService.logout(rotated.getRefreshToken());
      AuthContext.clear();

      // Verify rotated token itself was revoked with rotatedAt = 0
      RefreshTokenRecord rotatedRec = refreshTokenRepository.findByTokenHash(jwtTokenUtils.sha256Hex(rotated.getRefreshToken())).orElseThrow();
      assertTrue(rotatedRec.isRevoked());
      assertEquals(0L, rotatedRec.getRotatedAt());

      BusinessException exNew = assertThrows(
         BusinessException.class,
         () -> authService.refresh(rotated.getRefreshToken(), "device-L")
      );
      assertEquals(HttpStatus.UNAUTHORIZED, exNew.getStatus());

      // Explicit logout with null refreshToken clears all sessions & grace windows
      UserTokenVO login2 = loginWithDevice(authService, user.getEmail(), "Pass1234!", "device-L");
      UserTokenVO rotated2 = authService.refresh(login2.getRefreshToken(), "device-L");
      AuthContext.set(jwtTokenUtils.verifyAccessToken(rotated2.getToken()));
      authService.logout(null);
      AuthContext.clear();

      RefreshTokenRecord oldRec2 = refreshTokenRepository.findByTokenHash(jwtTokenUtils.sha256Hex(login2.getRefreshToken())).orElseThrow();
      assertEquals(0L, oldRec2.getRotatedAt());
      assertThrows(BusinessException.class, () -> authService.refresh(login2.getRefreshToken(), "device-L"));
   }

   @Test
   void deviceMismatchIsRejectedWhileMatchingOrLegacyNullSucceeds() {
      User user = createUser("Pass1234!");
      UserTokenVO login = loginWithDevice(authService, user.getEmail(), "Pass1234!", "device-A");

      BusinessException ex = assertThrows(
         BusinessException.class,
         () -> authService.refresh(login.getRefreshToken(), "device-B")
      );
      assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());

      // Legacy null deviceId succeeds and keeps device-A binding
      UserTokenVO legacyRefresh = authService.refresh(login.getRefreshToken(), null);
      RefreshTokenRecord rec = refreshTokenRepository.findByTokenHash(jwtTokenUtils.sha256Hex(legacyRefresh.getRefreshToken())).orElseThrow();
      assertEquals("device-A", rec.getDeviceId());

      // Matching device-A succeeds
      UserTokenVO matched = authService.refresh(legacyRefresh.getRefreshToken(), "device-A");
      assertNotNull(matched.getToken());
   }

   @Test
   void nonExpiringConfigUsesZeroExpiresAtUntilRevoked() {
      AuthServiceImpl nonExpiring = new AuthServiceImpl(
         cacheStore,
         userRepository,
         uniqueUidRepository,
         refreshTokenRepository,
         passwordEncoder,
         stringUtils,
         jwtTokenUtils,
         sessionRegistry
      );
      ReflectionTestUtils.setField(nonExpiring, "captchaExpireSeconds", 300L);
      ReflectionTestUtils.setField(nonExpiring, "refreshTokenExpireDays", 0L);
      ReflectionTestUtils.setField(nonExpiring, "refreshGraceSeconds", 60L);
      ReflectionTestUtils.setField(nonExpiring, "rateLimitMaxRequests", 50);
      ReflectionTestUtils.setField(nonExpiring, "rateLimitWindowSeconds", 60L);

      User user = createUser("Pass1234!");
      UserTokenVO tokens = loginWithDevice(nonExpiring, user.getEmail(), "Pass1234!", "device-never");
      RefreshTokenRecord rec = refreshTokenRepository.findByTokenHash(jwtTokenUtils.sha256Hex(tokens.getRefreshToken())).orElseThrow();
      assertEquals(0L, rec.getExpiresAt());

      UserTokenVO refreshed = nonExpiring.refresh(tokens.getRefreshToken(), "device-never");
      RefreshTokenRecord rec2 = refreshTokenRepository.findByTokenHash(jwtTokenUtils.sha256Hex(refreshed.getRefreshToken())).orElseThrow();
      assertEquals(0L, rec2.getExpiresAt());
   }

   @Test
   void changePasswordKeepsCurrentRefreshTokenWhenProvidedAndRevokesOthers() {
      User user = createUser("OldPass123!");
      UserTokenVO devA = loginWithDevice(authService, user.getEmail(), "OldPass123!", "dev-A");
      UserTokenVO devB = loginWithDevice(authService, user.getEmail(), "OldPass123!", "dev-B");

      userService.changePassword(
         user.getUid(),
         new ChangePasswordRequest("OldPass123!", "NewPass123!", devA.getRefreshToken())
      );

      // Device B is revoked immediately
      assertThrows(BusinessException.class, () -> authService.refresh(devB.getRefreshToken(), "dev-B"));

      // Device A stays usable
      UserTokenVO refreshedA = authService.refresh(devA.getRefreshToken(), "dev-A");
      assertNotNull(refreshedA.getToken());

      // Without currentRefreshToken, all devices are revoked
      userService.changePassword(
         user.getUid(),
         new ChangePasswordRequest("NewPass123!", "FinalPass123!")
      );
      assertThrows(BusinessException.class, () -> authService.refresh(refreshedA.getRefreshToken(), "dev-A"));
   }
}
