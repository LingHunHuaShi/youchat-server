package com.zzh.youchatbackend.module.push.service;

import com.zzh.youchatbackend.common.entity.po.User;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.ConversationRepository;
import com.zzh.youchatbackend.common.storage.PushRepository;
import com.zzh.youchatbackend.common.storage.UserRepository;
import com.zzh.youchatbackend.common.token.JwtTokenUtils;
import com.zzh.youchatbackend.module.chat.entity.po.ChatMessage;
import com.zzh.youchatbackend.module.chat.entity.po.UserConversation;
import com.zzh.youchatbackend.module.push.entity.PushDevice;
import com.zzh.youchatbackend.module.push.entity.PushSettings;
import com.zzh.youchatbackend.module.push.entity.vo.PushDeviceVO;
import com.zzh.youchatbackend.module.push.entity.vo.PushSettingsVO;
import com.zzh.youchatbackend.module.push.entity.vo.PushTestResultVO;
import com.zzh.youchatbackend.module.push.entity.vo.RegisterDeviceRequest;
import com.zzh.youchatbackend.module.push.entity.vo.UpdatePushSettingsRequest;
import com.zzh.youchatbackend.module.push.sender.ApnsSender;
import com.zzh.youchatbackend.module.push.sender.FcmSender;
import com.zzh.youchatbackend.module.push.sender.PushPayload;
import com.zzh.youchatbackend.module.push.sender.PushResult;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class PushService {
   private static final Logger log = LoggerFactory.getLogger(PushService.class);
   private static final int MAX_MUTED_CONVERSATIONS = 500;

   private final PushRepository pushRepository;
   private final UserRepository userRepository;
   private final ConversationRepository conversationRepository;
   private final FcmSender fcmSender;
   private final ApnsSender apnsSender;
   private final JwtTokenUtils jwtTokenUtils;

   public PushService(
      PushRepository pushRepository,
      UserRepository userRepository,
      ConversationRepository conversationRepository,
      FcmSender fcmSender,
      ApnsSender apnsSender,
      JwtTokenUtils jwtTokenUtils
   ) {
      this.pushRepository = pushRepository;
      this.userRepository = userRepository;
      this.conversationRepository = conversationRepository;
      this.fcmSender = fcmSender;
      this.apnsSender = apnsSender;
      this.jwtTokenUtils = jwtTokenUtils;
   }

   public String deviceKey(String provider, String token) {
      return this.jwtTokenUtils.sha256Hex(provider + ":" + token);
   }

   public PushDeviceVO registerDevice(String uid, RegisterDeviceRequest req) {
      String platform = normalizeUpper(req.getPlatform());
      String provider = normalizeUpper(req.getProvider());
      if (!"ANDROID".equals(platform) && !"IOS".equals(platform)) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Unsupported platform: " + req.getPlatform());
      }
      if (!"FCM".equals(provider) && !"APNS".equals(provider)) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Unsupported provider: " + req.getProvider());
      }
      String token = req.getToken().trim();
      if (token.isEmpty()) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Push token cannot be blank");
      }

      String apnsEnvironment = null;
      if ("APNS".equals(provider)) {
         apnsEnvironment = "sandbox".equalsIgnoreCase(trimToNull(req.getApnsEnvironment())) ? "sandbox" : "production";
      }

      String key = this.deviceKey(provider, token);
      long now = System.currentTimeMillis();
      long createdAt = this.pushRepository.findDevice(key).map(PushDevice::getCreatedAt).filter(t -> t > 0L).orElse(now);

      PushDevice device = PushDevice.builder()
         .deviceKey(key)
         .uid(uid)
         .platform(platform)
         .provider(provider)
         .token(token)
         .apnsEnvironment(apnsEnvironment)
         .appVersion(trimToNull(req.getAppVersion()))
         .locale(trimToNull(req.getLocale()))
         .createdAt(createdAt)
         .updatedAt(now)
         .build();
      this.pushRepository.upsertDevice(device);
      log.info("Registered push device: uid={}, platform={}, provider={}, env={}, key={}", uid, platform, provider, apnsEnvironment, shortKey(key));
      return this.toDeviceVO(device);
   }

   public void unregisterDevice(String uid, String providerRaw, String tokenRaw) {
      String provider = normalizeUpper(providerRaw);
      String token = tokenRaw == null ? "" : tokenRaw.trim();
      if (provider.isEmpty() || token.isEmpty()) {
         return;
      }
      String key = this.deviceKey(provider, token);
      Optional<PushDevice> existing = this.pushRepository.findDevice(key);
      if (existing.isPresent() && uid.equals(existing.get().getUid())) {
         this.pushRepository.deleteDevice(key);
         log.info("Unregistered push device: uid={}, provider={}, key={}", uid, provider, shortKey(key));
      }
   }

   public PushSettingsVO getSettings(String uid) {
      PushSettings settings = this.pushRepository.findSettings(uid).orElseGet(() -> PushSettings.defaults(uid));
      return this.toSettingsVO(uid, settings);
   }

   public PushSettingsVO updateSettings(String uid, UpdatePushSettingsRequest req) {
      PushSettings settings = this.pushRepository.findSettings(uid).orElseGet(() -> PushSettings.defaults(uid));
      if (req.getEnabled() != null) {
         settings.setEnabled(req.getEnabled());
      }
      if (req.getShowPreview() != null) {
         settings.setShowPreview(req.getShowPreview());
      }
      if (req.getSound() != null) {
         settings.setSound(req.getSound());
      }
      if (req.getFriendRequest() != null) {
         settings.setFriendRequest(req.getFriendRequest());
      }
      if (req.getMutedConversationIds() != null) {
         settings.setMutedConversationIds(sanitizeConversationIds(req.getMutedConversationIds()));
      }
      settings.setUid(uid);
      settings.setUpdatedAt(System.currentTimeMillis());
      this.pushRepository.saveSettings(settings);
      return this.toSettingsVO(uid, settings);
   }

   public PushSettingsVO setConversationMuted(String uid, String conversationId, boolean muted) {
      String cid = conversationId == null ? "" : conversationId.trim();
      if (cid.isEmpty()) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "conversationId is required");
      }
      PushSettings settings = this.pushRepository.findSettings(uid).orElseGet(() -> PushSettings.defaults(uid));
      Set<String> set = new LinkedHashSet<>(settings.getMutedConversationIds() == null ? List.of() : settings.getMutedConversationIds());
      if (muted) {
         if (set.size() >= MAX_MUTED_CONVERSATIONS && !set.contains(cid)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Muted conversation limit reached");
         }
         set.add(cid);
      } else {
         set.remove(cid);
      }
      settings.setUid(uid);
      settings.setMutedConversationIds(new ArrayList<>(set));
      settings.setUpdatedAt(System.currentTimeMillis());
      this.pushRepository.saveSettings(settings);
      return this.toSettingsVO(uid, settings);
   }

   public PushTestResultVO sendTestPush(String uid) {
      PushSettings settings = this.pushRepository.findSettings(uid).orElseGet(() -> PushSettings.defaults(uid));
      List<PushDevice> devices = this.pushRepository.listDevices(uid);
      PushPayload payload = new PushPayload(
         "TEST",
         "YouChat 测试推送",
         "通知推送通道工作正常",
         0,
         settings.isSound(),
         "test",
         Map.of("test", "true")
      );

      int sent = 0;
      int failed = 0;
      int notConfigured = 0;
      List<String> details = new ArrayList<>();
      for (PushDevice device : devices) {
         PushResult result = this.dispatchOne(device, payload);
         switch (result) {
            case OK -> {
               sent++;
               details.add(device.getProvider() + "(" + shortKey(device.getDeviceKey()) + "): OK");
            }
            case NOT_CONFIGURED -> {
               notConfigured++;
               details.add(device.getProvider() + "(" + shortKey(device.getDeviceKey()) + "): NOT_CONFIGURED");
            }
            case INVALID_TOKEN -> {
               failed++;
               details.add(device.getProvider() + "(" + shortKey(device.getDeviceKey()) + "): INVALID_TOKEN (removed)");
            }
            case ERROR -> {
               failed++;
               details.add(device.getProvider() + "(" + shortKey(device.getDeviceKey()) + "): ERROR");
            }
         }
      }
      return PushTestResultVO.builder()
         .deviceCount(devices.size())
         .sentCount(sent)
         .failedCount(failed)
         .notConfiguredCount(notConfigured)
         .details(details)
         .build();
   }

   @Async
   public void notifyNewMessage(String senderUid, String recipientUid, ChatMessage message) {
      try {
         if (recipientUid == null || recipientUid.equals(senderUid) || message == null) {
            return;
         }
         PushSettings settings = this.pushRepository.findSettings(recipientUid).orElseGet(() -> PushSettings.defaults(recipientUid));
         if (!settings.isEnabled()) {
            return;
         }
         List<String> muted = settings.getMutedConversationIds();
         if (muted != null && muted.contains(message.getConversationId())) {
            return;
         }
         List<PushDevice> devices = this.pushRepository.listDevices(recipientUid);
         if (devices.isEmpty()) {
            return;
         }

         String senderName = this.resolveDisplayName(senderUid);
         int badge = Math.max(1, this.conversationRepository.listByUser(recipientUid).stream().mapToInt(UserConversation::getUnreadCount).sum());
         String title = settings.isShowPreview() ? senderName : "YouChat";
         String preview = formatMessagePreview(message);
         String body = settings.isShowPreview() ? truncate(preview, 140) : "你收到一条新消息";
         Map<String, String> data = Map.of(
            "conversationId", message.getConversationId(),
            "senderUid", senderUid,
            "msgId", message.getMsgId() == null ? "" : message.getMsgId(),
            "seq", String.valueOf(message.getSeq())
         );
         PushPayload payload = new PushPayload("NEW_MESSAGE", title, body, badge, settings.isSound(), message.getConversationId(), data);
         this.dispatchAll(devices, payload);
      } catch (Exception e) {
         log.warn("notifyNewMessage failed for recipient={}: {}", recipientUid, e.getMessage());
      }
   }

   @Async
   public void notifyGroupMessage(
      String senderUid,
      String groupName,
      List<String> memberUids,
      ChatMessage message,
      List<String> mentionedUids
   ) {
      if (memberUids == null || message == null || "SYSTEM".equalsIgnoreCase(message.getMsgType())) {
         return;
      }
      String senderName = this.resolveDisplayName(senderUid);
      String basePreview = truncate(formatMessagePreview(message), 120);
      boolean mentionAll = mentionedUids != null && mentionedUids.contains("ALL");

      for (String recipientUid : memberUids) {
         if (recipientUid == null || recipientUid.equals(senderUid)) {
            continue;
         }
         try {
            boolean isMentioned = mentionAll || (mentionedUids != null && mentionedUids.contains(recipientUid));
            PushSettings settings = this.pushRepository.findSettings(recipientUid).orElseGet(() -> PushSettings.defaults(recipientUid));
            if (!settings.isEnabled()) {
               continue;
            }
            List<String> muted = settings.getMutedConversationIds();
            if (!isMentioned && muted != null && muted.contains(message.getConversationId())) {
               continue;
            }
            List<PushDevice> devices = this.pushRepository.listDevices(recipientUid);
            if (devices.isEmpty()) {
               continue;
            }
            int badge = Math.max(1, this.conversationRepository.listByUser(recipientUid).stream().mapToInt(UserConversation::getUnreadCount).sum());
            String title = settings.isShowPreview() ? (groupName == null || groupName.isBlank() ? "群聊消息" : groupName) : "YouChat";
            String prefix = isMentioned ? "[有人@你] " : "";
            String body = settings.isShowPreview() ? (prefix + senderName + ": " + basePreview) : (prefix + "你收到一条群消息");
            Map<String, String> data = Map.of(
               "conversationId", message.getConversationId(),
               "senderUid", senderUid,
               "msgId", message.getMsgId() == null ? "" : message.getMsgId(),
               "seq", String.valueOf(message.getSeq()),
               "mentioned", String.valueOf(isMentioned)
            );
            PushPayload payload = new PushPayload("NEW_MESSAGE", title, body, badge, settings.isSound(), message.getConversationId(), data);
            this.dispatchAll(devices, payload);
         } catch (Exception e) {
            log.warn("notifyGroupMessage failed for recipient={}: {}", recipientUid, e.getMessage());
         }
      }
   }

   @Async
   public void notifyFriendRequest(String applicantUid, String targetUid, String applyInfo) {
      try {
         if (targetUid == null || targetUid.equals(applicantUid)) {
            return;
         }
         PushSettings settings = this.pushRepository.findSettings(targetUid).orElseGet(() -> PushSettings.defaults(targetUid));
         if (!settings.isEnabled() || !settings.isFriendRequest()) {
            return;
         }
         List<PushDevice> devices = this.pushRepository.listDevices(targetUid);
         if (devices.isEmpty()) {
            return;
         }

         String applicantName = this.resolveDisplayName(applicantUid);
         String title = "新的好友申请";
         String body;
         if (settings.isShowPreview()) {
            if (applyInfo == null || applyInfo.isBlank()) {
               body = applicantName + " 请求添加你为好友";
            } else {
               body = applicantName + "：" + truncate(applyInfo.trim(), 100);
            }
         } else {
            body = "你收到一条新的好友申请";
         }
         PushPayload payload = new PushPayload(
            "FRIEND_REQUEST",
            title,
            body,
            1,
            settings.isSound(),
            "friend_requests",
            Map.of("applicantUid", applicantUid)
         );
         this.dispatchAll(devices, payload);
      } catch (Exception e) {
         log.warn("notifyFriendRequest failed for target={}: {}", targetUid, e.getMessage());
      }
   }

   @Async
   public void notifyFriendAccepted(String recipientUid, String peerUid, String conversationId) {
      try {
         if (recipientUid == null || recipientUid.equals(peerUid)) {
            return;
         }
         PushSettings settings = this.pushRepository.findSettings(recipientUid).orElseGet(() -> PushSettings.defaults(recipientUid));
         if (!settings.isEnabled() || !settings.isFriendRequest()) {
            return;
         }
         List<PushDevice> devices = this.pushRepository.listDevices(recipientUid);
         if (devices.isEmpty()) {
            return;
         }

         String peerName = this.resolveDisplayName(peerUid);
         String title = settings.isShowPreview() ? peerName : "YouChat";
         String body = settings.isShowPreview() ? "已通过你的好友申请，现在可以开始聊天了" : "你有新的好友动态";
         PushPayload payload = new PushPayload(
            "FRIEND_ACCEPTED",
            title,
            body,
            1,
            settings.isSound(),
            conversationId,
            Map.of("conversationId", conversationId, "senderUid", peerUid)
         );
         this.dispatchAll(devices, payload);
      } catch (Exception e) {
         log.warn("notifyFriendAccepted failed for recipient={}: {}", recipientUid, e.getMessage());
      }
   }

   public static String formatMessagePreview(ChatMessage message) {
      if (message == null) {
         return "";
      }
      if (message.isRecalled()) {
         return message.getContent() == null || message.getContent().isBlank() ? "撤回了一条消息" : message.getContent();
      }
      String type = message.getMsgType() == null ? "TEXT" : message.getMsgType().toUpperCase(Locale.ROOT);
      return switch (type) {
         case "IMAGE" -> "[图片]";
         case "VOICE" -> message.getMediaDurationMs() != null && message.getMediaDurationMs() > 0
            ? "[语音 " + Math.max(1, Math.round(message.getMediaDurationMs() / 1000.0)) + "\"]"
            : "[语音]";
         case "VIDEO" -> "[视频]";
         case "FILE" -> message.getFileName() != null && !message.getFileName().isBlank()
            ? "[文件] " + message.getFileName()
            : "[文件]";
         case "FORWARD" -> message.getForwardTitle() != null && !message.getForwardTitle().isBlank()
            ? "[聊天记录] " + message.getForwardTitle()
            : "[聊天记录]";
         default -> message.getContent() == null ? "" : message.getContent();
      };
   }

   private void dispatchAll(List<PushDevice> devices, PushPayload payload) {
      for (PushDevice device : devices) {
         this.dispatchOne(device, payload);
      }
   }

   private PushResult dispatchOne(PushDevice device, PushPayload payload) {
      PushResult result;
      if ("FCM".equalsIgnoreCase(device.getProvider())) {
         result = this.fcmSender.send(device, payload);
      } else if ("APNS".equalsIgnoreCase(device.getProvider())) {
         result = this.apnsSender.send(device, payload, workingEnv -> {
            device.setApnsEnvironment(workingEnv);
            device.setUpdatedAt(System.currentTimeMillis());
            this.pushRepository.upsertDevice(device);
            log.info("Adjusted APNs environment to {} for device {}", workingEnv, shortKey(device.getDeviceKey()));
         });
      } else {
         result = PushResult.NOT_CONFIGURED;
      }

      if (result == PushResult.INVALID_TOKEN) {
         this.pushRepository.deleteDevice(device.getDeviceKey());
      }
      return result;
   }

   private String resolveDisplayName(String uid) {
      return this.userRepository.findByUid(uid)
         .map(User::getNickName)
         .filter(n -> n != null && !n.isBlank())
         .orElse(uid);
   }

   private PushDeviceVO toDeviceVO(PushDevice d) {
      return PushDeviceVO.builder()
         .deviceKey(d.getDeviceKey())
         .platform(d.getPlatform())
         .provider(d.getProvider())
         .apnsEnvironment(d.getApnsEnvironment())
         .updatedAt(d.getUpdatedAt())
         .fcmConfigured(this.fcmSender.isConfigured())
         .apnsConfigured(this.apnsSender.isConfigured())
         .build();
   }

   private PushSettingsVO toSettingsVO(String uid, PushSettings s) {
      List<String> muted = s.getMutedConversationIds() == null ? List.of() : new ArrayList<>(s.getMutedConversationIds());
      return PushSettingsVO.builder()
         .enabled(s.isEnabled())
         .showPreview(s.isShowPreview())
         .sound(s.isSound())
         .friendRequest(s.isFriendRequest())
         .mutedConversationIds(muted)
         .updatedAt(s.getUpdatedAt())
         .fcmConfigured(this.fcmSender.isConfigured())
         .apnsConfigured(this.apnsSender.isConfigured())
         .registeredDeviceCount(this.pushRepository.listDevices(uid).size())
         .build();
   }

   private static List<String> sanitizeConversationIds(List<String> raw) {
      Set<String> cleaned = new LinkedHashSet<>();
      for (String item : raw) {
         if (item == null) {
            continue;
         }
         String t = item.trim();
         if (!t.isEmpty()) {
            cleaned.add(t);
            if (cleaned.size() >= MAX_MUTED_CONVERSATIONS) {
               break;
            }
         }
      }
      return new ArrayList<>(cleaned);
   }

   private static String normalizeUpper(String s) {
      return s == null ? "" : s.trim().toUpperCase(Locale.ROOT);
   }

   private static String trimToNull(String s) {
      if (s == null) {
         return null;
      }
      String t = s.trim();
      return t.isEmpty() ? null : t;
   }

   private static String truncate(String s, int maxLen) {
      if (s == null) {
         return "";
      }
      return s.length() > maxLen ? s.substring(0, maxLen) + "…" : s;
   }

   private static String shortKey(String key) {
      return key != null && key.length() > 10 ? key.substring(0, 10) : key;
   }
}
