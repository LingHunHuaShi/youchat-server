package com.zzh.youchatbackend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.zzh.youchatbackend.common.entity.po.User;
import com.zzh.youchatbackend.common.storage.ConversationRepository;
import com.zzh.youchatbackend.common.storage.PushRepository;
import com.zzh.youchatbackend.common.storage.UserRepository;
import com.zzh.youchatbackend.common.storage.cache.InMemoryCacheStore;
import com.zzh.youchatbackend.common.storage.memory.InMemoryPushRepository;
import com.zzh.youchatbackend.common.token.JwtTokenUtils;
import com.zzh.youchatbackend.common.token.RsaKeyProvider;
import com.zzh.youchatbackend.module.chat.entity.po.ChatMessage;
import com.zzh.youchatbackend.module.chat.entity.po.UserConversation;
import com.zzh.youchatbackend.module.push.entity.PushDevice;
import com.zzh.youchatbackend.module.push.entity.vo.PushDeviceVO;
import com.zzh.youchatbackend.module.push.entity.vo.PushSettingsVO;
import com.zzh.youchatbackend.module.push.entity.vo.RegisterDeviceRequest;
import com.zzh.youchatbackend.module.push.entity.vo.UpdatePushSettingsRequest;
import com.zzh.youchatbackend.module.push.sender.ApnsSender;
import com.zzh.youchatbackend.module.push.sender.FcmSender;
import com.zzh.youchatbackend.module.push.sender.PushPayload;
import com.zzh.youchatbackend.module.push.sender.PushResult;
import com.zzh.youchatbackend.module.push.service.PushService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class PushModuleTest {

   @Test
   void deviceRegistrationRebindAndUnregister() {
      PushRepository pushRepo = new InMemoryPushRepository();
      UserRepository userRepo = mock(UserRepository.class);
      ConversationRepository convRepo = mock(ConversationRepository.class);
      FcmSender fcmSender = mock(FcmSender.class);
      ApnsSender apnsSender = mock(ApnsSender.class);
      JwtTokenUtils jwtUtils = new JwtTokenUtils(mock(RsaKeyProvider.class), new InMemoryCacheStore());

      PushService service = new PushService(pushRepo, userRepo, convRepo, fcmSender, apnsSender, jwtUtils);

      RegisterDeviceRequest req = new RegisterDeviceRequest("ANDROID", "FCM", "tok_123", null, "1.0.0", "zh-CN");
      PushDeviceVO first = service.registerDevice("u1", req);
      assertEquals("FCM", first.getProvider());
      assertEquals(1, pushRepo.listDevices("u1").size());
      assertEquals(0, pushRepo.listDevices("u2").size());

      // Re-bind same token to another user on same device
      PushDeviceVO second = service.registerDevice("u2", req);
      assertEquals(first.getDeviceKey(), second.getDeviceKey());
      assertEquals(0, pushRepo.listDevices("u1").size());
      assertEquals(1, pushRepo.listDevices("u2").size());

      // Unregister by wrong user is ignored
      service.unregisterDevice("u1", "FCM", "tok_123");
      assertEquals(1, pushRepo.listDevices("u2").size());

      // Unregister by owner removes device
      service.unregisterDevice("u2", "FCM", "tok_123");
      assertEquals(0, pushRepo.listDevices("u2").size());
   }

   @Test
   void settingsDefaultsPartialUpdateAndMuteToggle() {
      PushRepository pushRepo = new InMemoryPushRepository();
      PushService service = new PushService(
         pushRepo,
         mock(UserRepository.class),
         mock(ConversationRepository.class),
         mock(FcmSender.class),
         mock(ApnsSender.class),
         new JwtTokenUtils(mock(RsaKeyProvider.class), new InMemoryCacheStore())
      );

      PushSettingsVO defaults = service.getSettings("u1");
      assertTrue(defaults.isEnabled());
      assertTrue(defaults.isShowPreview());
      assertTrue(defaults.isSound());
      assertTrue(defaults.isFriendRequest());
      assertTrue(defaults.getMutedConversationIds().isEmpty());

      PushSettingsVO updated = service.updateSettings(
         "u1",
         new UpdatePushSettingsRequest(null, false, null, false, null)
      );
      assertTrue(updated.isEnabled());
      assertFalse(updated.isShowPreview());
      assertTrue(updated.isSound());
      assertFalse(updated.isFriendRequest());

      PushSettingsVO muted = service.setConversationMuted("u1", "conv_1", true);
      assertEquals(List.of("conv_1"), muted.getMutedConversationIds());

      PushSettingsVO unmuted = service.setConversationMuted("u1", "conv_1", false);
      assertTrue(unmuted.getMutedConversationIds().isEmpty());
   }

   @Test
   void notifyNewMessageRespectsEnabledMutedAndPreviewSettings() {
      PushRepository pushRepo = new InMemoryPushRepository();
      UserRepository userRepo = mock(UserRepository.class);
      ConversationRepository convRepo = mock(ConversationRepository.class);
      FcmSender fcmSender = mock(FcmSender.class);
      ApnsSender apnsSender = mock(ApnsSender.class);
      JwtTokenUtils jwtUtils = new JwtTokenUtils(mock(RsaKeyProvider.class), new InMemoryCacheStore());

      when(userRepo.findByUid("sender")).thenReturn(Optional.of(User.builder().uid("sender").nickName("Alice").build()));
      when(convRepo.listByUser("rcpt")).thenReturn(List.of(UserConversation.builder().uid("rcpt").conversationId("c1").unreadCount(3).build()));
      when(fcmSender.send(any(PushDevice.class), any(PushPayload.class))).thenReturn(PushResult.OK);

      PushService service = new PushService(pushRepo, userRepo, convRepo, fcmSender, apnsSender, jwtUtils);
      service.registerDevice("rcpt", new RegisterDeviceRequest("ANDROID", "FCM", "tok_rcpt", null, "1.0.0", "zh-CN"));

      ChatMessage msg = ChatMessage.builder()
         .msgId("m1")
         .conversationId("c1")
         .seq(1L)
         .senderUid("sender")
         .receiverUid("rcpt")
         .content("Secret message text")
         .build();

      // Disabled -> no push
      service.updateSettings("rcpt", new UpdatePushSettingsRequest(false, null, null, null, null));
      service.notifyNewMessage("sender", "rcpt", msg);
      verify(fcmSender, never()).send(any(), any());

      // Enabled but muted -> no push
      service.updateSettings("rcpt", new UpdatePushSettingsRequest(true, null, null, null, List.of("c1")));
      service.notifyNewMessage("sender", "rcpt", msg);
      verify(fcmSender, never()).send(any(), any());

      // Enabled, unmuted, showPreview=false -> redacted body
      service.updateSettings("rcpt", new UpdatePushSettingsRequest(true, false, false, true, List.of()));
      service.notifyNewMessage("sender", "rcpt", msg);
      ArgumentCaptor<PushPayload> captor = ArgumentCaptor.forClass(PushPayload.class);
      verify(fcmSender).send(any(PushDevice.class), captor.capture());
      PushPayload sent = captor.getValue();
      assertNotNull(sent);
      assertEquals("NEW_MESSAGE", sent.type());
      assertEquals("YouChat", sent.title());
      assertEquals("你收到一条新消息", sent.body());
      assertEquals(3, sent.badge());
      assertFalse(sent.sound());
      assertEquals("c1", sent.data().get("conversationId"));
   }
}
