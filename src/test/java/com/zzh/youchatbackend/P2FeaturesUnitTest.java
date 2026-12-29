package com.zzh.youchatbackend;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zzh.youchatbackend.common.entity.enums.PrivacyLevelEnum;
import com.zzh.youchatbackend.common.entity.po.User;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.*;
import com.zzh.youchatbackend.common.storage.memory.InMemoryStorageConfig;
import com.zzh.youchatbackend.common.token.RsaKeyProvider;
import com.zzh.youchatbackend.module.chat.entity.enums.GroupMemberRole;
import com.zzh.youchatbackend.module.chat.entity.po.ChatMessage;
import com.zzh.youchatbackend.module.chat.entity.vo.*;
import com.zzh.youchatbackend.module.chat.service.ChatService;
import com.zzh.youchatbackend.module.chat.service.ContactService;
import com.zzh.youchatbackend.module.chat.service.impl.GroupServiceImpl;
import com.zzh.youchatbackend.module.media.entity.vo.MediaObjectVO;
import com.zzh.youchatbackend.module.media.entity.vo.PresignMediaRequest;
import com.zzh.youchatbackend.module.media.entity.vo.PresignUploadVO;
import com.zzh.youchatbackend.module.media.service.MediaService;
import com.zzh.youchatbackend.module.media.service.MediaSigningUtils;
import com.zzh.youchatbackend.module.media.store.AwsSigV4Signer;
import com.zzh.youchatbackend.module.media.store.InMemoryMediaBlobStore;
import com.zzh.youchatbackend.module.push.service.PushService;
import com.zzh.youchatbackend.module.utils.StringUtils;
import com.zzh.youchatbackend.module.ws.WebSocketSessionRegistry;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

class P2FeaturesUnitTest {
   private UserRepository userRepo;
   private GroupRepository groupRepo;
   private GroupMemberRepository groupMemberRepo;
   private GroupJoinRequestRepository joinReqRepo;
   private ContactRepository contactRepo;
   private ContactApplyRepository applyRepo;
   private ConversationRepository convRepo;
   private MessageRepository msgRepo;
   private MediaRepository mediaRepo;
   private MediaService mediaService;
   private GroupServiceImpl groupService;
   private ContactService contactService;
   private ChatService chatService;
   private MediaSigningUtils signingUtils;

   @BeforeEach
   void setUp() {
      InMemoryStorageConfig cfg = new InMemoryStorageConfig();
      userRepo = cfg.userRepository();
      groupRepo = cfg.groupRepository();
      groupMemberRepo = cfg.groupMemberRepository();
      joinReqRepo = cfg.groupJoinRequestRepository();
      contactRepo = cfg.contactRepository();
      applyRepo = cfg.contactApplyRepository();
      convRepo = cfg.conversationRepository();
      msgRepo = cfg.messageRepository();
      mediaRepo = cfg.mediaRepository();

      ObjectMapper om = new ObjectMapper();
      WebSocketSessionRegistry wsRegistry = new WebSocketSessionRegistry(om);
      PushService pushService = mock(PushService.class);
      signingUtils = new MediaSigningUtils("test-secret-key-for-hmac-123456", mock(RsaKeyProvider.class));
      mediaService = new MediaService(mediaRepo, new InMemoryMediaBlobStore(), signingUtils, 12 * 1024 * 1024L);

      MockEnvironment env = new MockEnvironment().withProperty("user.uidLength", "12");
      groupService = new GroupServiceImpl(
         groupRepo, groupMemberRepo, joinReqRepo, contactRepo, convRepo, msgRepo,
         userRepo, mediaService, wsRegistry, env, new StringUtils(env)
      );
      contactService = new ContactService(contactRepo, applyRepo, convRepo, userRepo, wsRegistry, pushService);
      chatService = new ChatService(
         convRepo, msgRepo, contactRepo, groupRepo, groupMemberRepo,
         userRepo, mediaService, wsRegistry, pushService, om, 120_000L
      );

      for (String[] u : new String[][]{
         {"u1", "Alice", "alice@test.com"},
         {"u2", "Bob", "bob@test.com"},
         {"u3", "Carol", "carol@test.com"},
         {"u4", "Dave", "dave@test.com"}
      }) {
         userRepo.save(User.builder()
            .uid(u[0]).nickName(u[1]).email(u[2]).privacyLevel(PrivacyLevelEnum.LEVEL_0).build());
      }
   }

   @Test
   void groupLifecyclePermissionsMentionsAndRecall() {
      GroupDetailVO g = groupService.createGroupJson(
         CreateGroupRequest.builder()
            .groupName("Test Squad")
            .groupNotice("Welcome")
            .privacyLevel(PrivacyLevelEnum.LEVEL_1)
            .joinApprovalRequired(true)
            .memberUids(List.of("u2"))
            .build(),
         "u1",
         "https://youchat-im.cloud.run/api"
      );
      String gid = g.getGid();
      String cid = g.getConversationId();
      assertEquals(2, g.getMemberCount());
      assertEquals(GroupMemberRole.OWNER, g.getMyRole());

      // Search finds group
      assertEquals(1, groupService.searchGroups("Squad", 10, "u3").size());

      // u3 applies -> PENDING
      Map<String, Object> joinRes = groupService.joinGroup(gid, "Let me in", "u3");
      assertEquals("PENDING", joinRes.get("status"));
      String reqId = (String)joinRes.get("requestId");
      assertEquals(1, groupService.listPendingRequestsForAdmin("u1").size());

      // Owner approves u3
      groupService.handleJoinRequest(gid, reqId, "APPROVE", "u1");
      assertEquals(3, groupService.listMembers(gid, "u3").size());

      // u2 (regular member) invites u4 -> needs approval
      Map<String, Object> inviteRes = groupService.inviteMembers(gid, List.of("u4"), "friend", "u2");
      assertTrue(((List<?>)inviteRes.get("pendingApproval")).contains("u4"));

      // Owner promotes u2 to ADMIN
      GroupMemberVO promoted = groupService.updateMemberRole(gid, "u2", "ADMIN", "u1");
      assertEquals(GroupMemberRole.ADMIN, promoted.getRole());

      // Regular member u3 cannot mention @ALL
      assertThrows(BusinessException.class, () -> chatService.sendMessage("u3", cid,
         SendMessageRequest.builder().clientMsgId("m_all_fail").content("hi all").mentionedUids(List.of("ALL")).build(), null));

      // Admin u2 mentions u3 -> increments u3 mentionCount
      ChatMessage adminMsg = chatService.sendMessage("u2", cid,
         SendMessageRequest.builder().clientMsgId("m_mention").content("@Carol ping").mentionedUids(List.of("u3")).build(), null);
      ConversationVO u3Conv = chatService.listConversations("u3").get(0);
      assertEquals(1, u3Conv.getMentionCount());

      // Reply to message
      ChatMessage reply = chatService.sendMessage("u3", cid,
         SendMessageRequest.builder().clientMsgId("m_reply").content("pong").replyToMsgId(adminMsg.getMsgId()).build(), null);
      assertEquals(adminMsg.getMsgId(), reply.getReplyToMsgId());
      assertEquals("Bob", reply.getReplyToSenderName());

      // Read receipt tracking in group
      chatService.markRead("u3", cid, reply.getSeq());
      MessageReadReceiptVO receipt = chatService.getMessageReaders("u2", cid, adminMsg.getSeq());
      assertEquals(1, receipt.getReadCount());
      assertEquals(2, receipt.getTotalRecipients());

      // Group admin u2 recalls regular member u3's message
      ChatMessage recalled = chatService.recallMessage("u2", cid, reply.getMsgId());
      assertTrue(recalled.isRecalled());

      // Owner tries to leave without transfer -> blocked
      assertThrows(BusinessException.class, () -> groupService.leaveGroup(gid, "u1"));

      // Owner transfers to u2, then u1 leaves cleanly
      groupService.transferOwner(gid, "u2", "u1");
      groupService.leaveGroup(gid, "u1");
      assertEquals(2, groupService.listMembers(gid, "u2").size());

      // New owner dissolves group
      groupService.deleteGroup(gid, "u2");
      assertThrows(BusinessException.class, () -> chatService.sendMessage("u2", cid,
         SendMessageRequest.builder().clientMsgId("after_dissolve").content("hi").build(), null));
   }

   @Test
   void mediaPresignUploadCompleteThumbnailAndSigV4() throws Exception {
      // Create a 800x400 PNG image
      BufferedImage img = new BufferedImage(800, 400, BufferedImage.TYPE_INT_RGB);
      Graphics2D g = img.createGraphics();
      g.setColor(Color.BLUE);
      g.fillRect(0, 0, 800, 400);
      g.dispose();
      ByteArrayOutputStream baos = new ByteArrayOutputStream();
      ImageIO.write(img, "png", baos);
      byte[] pngBytes = baos.toByteArray();

      PresignUploadVO presign = mediaService.presign(
         "u1",
         new PresignMediaRequest("IMAGE", "sample.png", "image/png", pngBytes.length, null, null, null, false),
         "https://youchat-im.cloud.run/api"
      );
      URI uploadUri = URI.create(presign.getUploadUrl());
      String query = uploadUri.getQuery();
      long exp = 0;
      String sig = "";
      for (String kv : query.split("&")) {
         if (kv.startsWith("exp=")) exp = Long.parseLong(kv.substring(4));
         if (kv.startsWith("sig=")) sig = kv.substring(4);
      }

      final long finalExp = exp;
      final String finalSig = sig;
      // Tampered sig rejected
      assertThrows(BusinessException.class, () -> mediaService.handleDirectUpload(presign.getMediaId(), "data", finalExp, "bad_sig", pngBytes, "image/png"));

      // Valid direct upload
      mediaService.handleDirectUpload(presign.getMediaId(), "data", finalExp, finalSig, pngBytes, "image/png");
      MediaObjectVO completed = mediaService.complete("u1", presign.getMediaId(), "https://youchat-im.cloud.run/api");
      assertEquals("READY", completed.getStatus());
      assertEquals(800, completed.getWidth());
      assertEquals(400, completed.getHeight());
      assertNotNull(completed.getThumbnailUrl());

      // Download thumbnail works and is smaller JPEG
      MediaService.DownloadData thumb = mediaService.download(presign.getMediaId(), true, null, null, true);
      assertEquals("image/jpeg", thumb.mimeType());
      assertTrue(thumb.bytes().length > 0);

      // Verify SigV4 presigner outputs required query params
      String s3Url = AwsSigV4Signer.presignUrl(
         "PUT", "https://s3.us-east-1.amazonaws.com", "us-east-1", "my-bucket",
         "media/image/abc/data", "AKIAEXAMPLE", "SECRETKEY", false, 900, Instant.ofEpochSecond(1700000000L)
      );
      assertTrue(s3Url.contains("X-Amz-Algorithm=AWS4-HMAC-SHA256"));
      assertTrue(s3Url.contains("X-Amz-Signature="));
      assertTrue(s3Url.startsWith("https://my-bucket.s3.us-east-1.amazonaws.com/media/image/abc/data?"));
   }

   @Test
   void conversationsPinClearDeleteForwardAndBlacklist() {
      // LEVEL_0 users auto-accept friend requests
      contactService.applyFriend("u1", "u2", "");
      contactService.applyFriend("u1", "u3", "");

      ConversationVO c12 = chatService.openDirectConversation("u1", "u2");
      ConversationVO c13 = chatService.openDirectConversation("u1", "u3");

      // Update remark and friend group
      ContactVO updatedContact = contactService.updateContact("u1", "u2", new UpdateContactRequest("Bobby", "Work"));
      assertEquals("Bobby", updatedContact.getRemark());
      assertEquals(List.of("Work"), contactService.listFriendGroups("u1"));

      ChatMessage m1 = chatService.sendMessage("u1", c12.getConversationId(),
         SendMessageRequest.builder().clientMsgId("d1").content("Hello Bob").build(), null);
      ChatMessage m2 = chatService.sendMessage("u2", c12.getConversationId(),
         SendMessageRequest.builder().clientMsgId("d2").content("Hi Alice").build(), null);

      // Pin c13 above c12
      chatService.setPinned("u1", c13.getConversationId(), true);
      List<ConversationVO> convs = chatService.listConversations("u1");
      assertEquals(c13.getConversationId(), convs.get(0).getConversationId());
      assertTrue(convs.get(0).isPinned());

      // Merged forward m1+m2 from c12 -> c13
      List<ChatMessage> forwarded = chatService.forwardMessages("u1",
         ForwardMessagesRequest.builder()
            .mode("MERGED")
            .sourceConversationId(c12.getConversationId())
            .messageIds(List.of(m1.getMsgId(), m2.getMsgId()))
            .targetConversationIds(List.of(c13.getConversationId()))
            .title("Alice & Bob")
            .build(),
         "https://youchat-im.cloud.run/api");
      assertEquals(1, forwarded.size());
      assertEquals("FORWARD", forwarded.get(0).getMsgType());
      assertTrue(forwarded.get(0).getForwardItemsJson().contains("Hello Bob"));

      // Clear history for u1 in c12 (u2 still sees history)
      chatService.clearHistory("u1", c12.getConversationId());
      assertTrue(chatService.listMessages("u1", c12.getConversationId(), null, null, 50).isEmpty());
      assertEquals(2, chatService.listMessages("u2", c12.getConversationId(), null, null, 50).size());

      // Delete (hide) c12 for u1, then u2 sends message -> reappears!
      chatService.deleteConversation("u1", c12.getConversationId(), false);
      assertEquals(1, chatService.listConversations("u1").size());
      chatService.sendMessage("u2", c12.getConversationId(),
         SendMessageRequest.builder().clientMsgId("d3").content("Ping again").build(), null);
      assertEquals(2, chatService.listConversations("u1").size());

      // Blacklist blocks sending, unblock restores it
      contactService.blockUser("u1", "u2");
      assertEquals(1, contactService.listBlacklist("u1").size());
      assertThrows(BusinessException.class, () -> chatService.sendMessage("u2", c12.getConversationId(),
         SendMessageRequest.builder().clientMsgId("blocked_msg").content("nope").build(), null));

      contactService.unblockUser("u1", "u2");
      assertTrue(contactService.listBlacklist("u1").isEmpty());
      assertNotNull(chatService.sendMessage("u2", c12.getConversationId(),
         SendMessageRequest.builder().clientMsgId("unblocked_msg").content("back").build(), null));
   }
}
