package com.zzh.youchatbackend.module.common.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zzh.youchatbackend.common.entity.po.User;
import com.zzh.youchatbackend.common.entity.query.UserQuery;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.RefreshTokenRepository;
import com.zzh.youchatbackend.common.storage.UserRepository;
import com.zzh.youchatbackend.common.token.JwtTokenUtils;
import com.zzh.youchatbackend.module.common.entity.vo.ChangePasswordRequest;
import com.zzh.youchatbackend.module.common.entity.vo.UpdateProfileRequest;
import com.zzh.youchatbackend.module.common.entity.vo.UserVO;
import com.zzh.youchatbackend.module.common.service.UserService;
import com.zzh.youchatbackend.module.media.entity.MediaObject;
import com.zzh.youchatbackend.module.media.service.MediaService;
import com.zzh.youchatbackend.module.ws.WebSocketSessionRegistry;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
   private final UserRepository userRepository;
   private final RefreshTokenRepository refreshTokenRepository;
   private final JwtTokenUtils jwtTokenUtils;
   private final PasswordEncoder passwordEncoder;
   private final WebSocketSessionRegistry sessionRegistry;
   private final MediaService mediaService;

   public UserServiceImpl(
      UserRepository userRepository,
      RefreshTokenRepository refreshTokenRepository,
      JwtTokenUtils jwtTokenUtils,
      PasswordEncoder passwordEncoder,
      WebSocketSessionRegistry sessionRegistry,
      MediaService mediaService
   ) {
      this.userRepository = userRepository;
      this.refreshTokenRepository = refreshTokenRepository;
      this.jwtTokenUtils = jwtTokenUtils;
      this.passwordEncoder = passwordEncoder;
      this.sessionRegistry = sessionRegistry;
      this.mediaService = mediaService;
   }

   @Override
   public Page<UserVO> getPagedUserList(UserQuery userQuery, Integer pageNum, Integer pageSize) {
      int safePage = pageNum != null && pageNum >= 1 ? pageNum : 1;
      int safeSize = pageSize != null && pageSize >= 1 ? Math.min(pageSize, 100) : 10;
      List<User> filtered = this.getUserList(userQuery);
      int start = Math.min((safePage - 1) * safeSize, filtered.size());
      int end = Math.min(start + safeSize, filtered.size());
      List<UserVO> records = filtered.subList(start, end).stream().map(u -> UserVO.of(u, this.sessionRegistry.isOnline(u.getUid()))).toList();
      Page<UserVO> page = new Page<>((long)safePage, (long)safeSize, (long)filtered.size());
      page.setRecords(records);
      return page;
   }

   @Override
   public List<User> getUserList(UserQuery q) {
      return this.userRepository.findAll().stream()
         .filter(u -> q == null || q.getUid() == null || q.getUid().equals(u.getUid()))
         .filter(u -> q == null || q.getUidFuzzy() == null || this.contains(u.getUid(), q.getUidFuzzy()))
         .filter(u -> q == null || q.getEmail() == null || q.getEmail().equalsIgnoreCase(u.getEmail()))
         .filter(u -> q == null || q.getEmailFuzzy() == null || this.contains(u.getEmail(), q.getEmailFuzzy()))
         .filter(u -> q == null || q.getNickName() == null || q.getNickName().equals(u.getNickName()))
         .filter(u -> q == null || q.getNickNameFuzzy() == null || this.contains(u.getNickName(), q.getNickNameFuzzy()))
         .filter(u -> q == null || q.getGender() == null || q.getGender() == u.getGender())
         .filter(u -> q == null || q.getStatus() == null || q.getStatus() == u.getStatus())
         .filter(u -> q == null || q.getPrivacyLevel() == null || q.getPrivacyLevel() == u.getPrivacyLevel())
         .toList();
   }

   @Override
   public User getUser(UserQuery userQuery) {
      return this.getUserList(userQuery).stream().findFirst().orElse(null);
   }

   @Override
   public UserVO getUserVOByUid(String uid) {
      User user = this.userRepository.findByUid(uid).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "User not found"));
      return UserVO.of(user, this.sessionRegistry.isOnline(uid));
   }

   @Override
   public List<UserVO> searchUsers(String keyword, int limit) {
      int safeLimit = Math.max(1, Math.min(limit, 50));
      return this.userRepository.search(keyword, safeLimit).stream().map(u -> UserVO.of(u, this.sessionRegistry.isOnline(u.getUid()))).toList();
   }

   @Override
   public UserVO updateProfile(String uid, UpdateProfileRequest request) {
      User user = this.userRepository.findByUid(uid).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "User not found"));
      if (request.getNickName() != null && !request.getNickName().isBlank()) {
         user.setNickName(request.getNickName().trim());
      }
      if (request.getGender() != null) {
         user.setGender(request.getGender());
      }
      if (request.getPrivacyLevel() != null) {
         user.setPrivacyLevel(request.getPrivacyLevel());
      }
      if (request.getIntroduction() != null) {
         user.setIntroduction(request.getIntroduction().trim());
      }
      if (request.getAreaName() != null) {
         user.setAreaName(request.getAreaName().trim());
      }
      if (request.getAreaCode() != null) {
         user.setAreaCode(request.getAreaCode().trim());
      }
      if (request.getAvatarUrl() != null && !request.getAvatarUrl().isBlank()) {
         user.setAvatarUrl(request.getAvatarUrl().trim());
      }
      if (request.getAvatarMediaId() != null && !request.getAvatarMediaId().isBlank()) {
         user.setAvatarMediaId(request.getAvatarMediaId().trim());
      }
      this.userRepository.update(user);
      return UserVO.of(user, this.sessionRegistry.isOnline(uid));
   }

   @Override
   public UserVO updateAvatar(String uid, String mediaId, String avatarUrl, String apiBaseUrl) {
      User user = this.userRepository.findByUid(uid).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "User not found"));
      if (mediaId != null && !mediaId.isBlank()) {
         MediaObject media = this.mediaService.requireReady(mediaId.trim());
         if (!uid.equals(media.getOwnerUid())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "Not owner of this avatar media");
         }
         String resolvedUrl = this.mediaService.buildDownloadUrl(media, apiBaseUrl, media.getThumbnailKey() != null);
         user.setAvatarMediaId(media.getMediaId());
         user.setAvatarUrl(resolvedUrl);
      } else if (avatarUrl != null && !avatarUrl.isBlank()) {
         user.setAvatarUrl(avatarUrl.trim());
      } else {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "mediaId or avatarUrl is required");
      }
      this.userRepository.update(user);
      return UserVO.of(user, this.sessionRegistry.isOnline(uid));
   }

   @Override
   public void changePassword(String uid, ChangePasswordRequest request) {
      User user = this.userRepository.findByUid(uid).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "User not found"));
      if (!this.passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
      }
      user.setPassword(this.passwordEncoder.encode(request.getNewPassword()));
      this.userRepository.update(user);
      String currentRt = request.getCurrentRefreshToken();
      if (currentRt != null && !currentRt.isBlank()) {
         this.refreshTokenRepository.revokeAllForUserExcept(uid, this.jwtTokenUtils.sha256Hex(currentRt.trim()));
      } else {
         this.refreshTokenRepository.revokeAllForUser(uid);
      }
   }

   private boolean contains(String haystack, String needle) {
      return haystack != null && needle != null && haystack.toLowerCase(Locale.ROOT).contains(needle.toLowerCase(Locale.ROOT));
   }
}
