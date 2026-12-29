package com.zzh.youchatbackend.module.chat.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zzh.youchatbackend.common.entity.enums.GroupStatsEnum;
import com.zzh.youchatbackend.common.entity.po.Group;
import com.zzh.youchatbackend.common.entity.po.User;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.AppendMessageResult;
import com.zzh.youchatbackend.common.storage.ContactRepository;
import com.zzh.youchatbackend.common.storage.ConversationRepository;
import com.zzh.youchatbackend.common.storage.GroupMemberRepository;
import com.zzh.youchatbackend.common.storage.GroupRepository;
import com.zzh.youchatbackend.common.storage.MessageRepository;
import com.zzh.youchatbackend.common.storage.UserRepository;
import com.zzh.youchatbackend.module.chat.entity.enums.ContactStatusEnum;
import com.zzh.youchatbackend.module.chat.entity.enums.GroupMemberRole;
import com.zzh.youchatbackend.module.chat.entity.po.ChatMessage;
import com.zzh.youchatbackend.module.chat.entity.po.Contact;
import com.zzh.youchatbackend.module.chat.entity.po.Conversation;
import com.zzh.youchatbackend.module.chat.entity.po.GroupMember;
import com.zzh.youchatbackend.module.chat.entity.po.UserConversation;
import com.zzh.youchatbackend.module.chat.entity.vo.ConversationVO;
import com.zzh.youchatbackend.module.chat.entity.vo.ForwardMessagesRequest;
import com.zzh.youchatbackend.module.chat.entity.vo.MessageReadReceiptVO;
import com.zzh.youchatbackend.module.chat.entity.vo.SendMessageRequest;
import com.zzh.youchatbackend.module.common.entity.vo.UserVO;
import com.zzh.youchatbackend.module.media.entity.MediaObject;
import com.zzh.youchatbackend.module.media.service.MediaService;
import com.zzh.youchatbackend.module.push.service.PushService;
import com.zzh.youchatbackend.module.ws.WebSocketSessionRegistry;
import com.zzh.youchatbackend.module.ws.WsFrame;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class ChatService {
   private static final Set<String> ALLOWED_MSG_TYPES = Set.of("TEXT", "IMAGE", "VOICE", "FILE", "VIDEO", "FORWARD");
   private static final Set<String> MEDIA_MSG_TYPES = Set.of("IMAGE", "VOICE", "FILE", "VIDEO");

   private final ConversationRepository conversationRepository;
   private final MessageRepository messageRepository;
   private final ContactRepository contactRepository;
   private final GroupRepository groupRepository;
   private final GroupMemberRepository groupMemberRepository;
   private final UserRepository userRepository;
   private final MediaService mediaService;
   private final WebSocketSessionRegistry sessionRegistry;
   private final PushService pushService;
   private final ObjectMapper objectMapper;
   private final long recallWindowMs;

   public ChatService(
      ConversationRepository conversationRepository,
      MessageRepository messageRepository,
      ContactRepository contactRepository,
      GroupRepository groupRepository,
      GroupMemberRepository groupMemberRepository,
      UserRepository userRepository,
      MediaService mediaService,
      WebSocketSessionRegistry sessionRegistry,
      PushService pushService,
      ObjectMapper objectMapper,
      @Value("${youchat.chat.recall-window-ms:120000}") long recallWindowMs
   ) {
      this.conversationRepository = conversationRepository;
      this.messageRepository = messageRepository;
      this.contactRepository = contactRepository;
      this.groupRepository = groupRepository;
      this.groupMemberRepository = groupMemberRepository;
      this.userRepository = userRepository;
      this.mediaService = mediaService;
      this.sessionRegistry = sessionRegistry;
      this.pushService = pushService;
      this.objectMapper = objectMapper;
      this.recallWindowMs = recallWindowMs;
   }

   public List<ConversationVO> listConversations(String uid) {
      return this.conversationRepository.listByUser(uid).stream()
         .map(uc -> this.toConversationVO(uid, uc))
         .toList();
   }

   public ConversationVO openDirectConversation(String uid, String peerUid) {
      if (uid.equals(peerUid)) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Cannot start conversation with yourself");
      }
      this.assertActiveFriendship(uid, peerUid);
      Conversation conv = this.conversationRepository.getOrCreateDirect(uid, peerUid);
      return this.conversationRepository.findUserConversation(uid, conv.getConversationId())
         .map(uc -> this.toConversationVO(uid, uc))
         .orElseGet(() -> ConversationVO.builder()
            .conversationId(conv.getConversationId())
            .type(conv.getType())
            .peerUid(peerUid)
            .peer(this.userRepository.findByUid(peerUid).map(u -> UserVO.of(u, this.sessionRegistry.isOnline(peerUid))).orElse(null))
            .lastSeq(conv.getLastSeq())
            .lastMessagePreview(conv.getLastMessagePreview())
            .lastMessageSenderUid(conv.getLastMessageSenderUid())
            .lastMessageTime(conv.getLastMessageTime())
            .build());
   }

   public List<ChatMessage> listMessages(String uid, String conversationId, Long afterSeq, Long beforeSeq, int limit) {
      Conversation conv = this.requireParticipant(uid, conversationId);
      long clearedBefore = this.conversationRepository.findUserConversation(uid, conv.getConversationId())
         .map(UserConversation::getClearedBeforeSeq)
         .orElse(0L);
      int safeLimit = Math.max(1, Math.min(limit, 100));
      return afterSeq != null
         ? this.messageRepository.listAfterSeq(conv.getConversationId(), afterSeq, clearedBefore, safeLimit)
         : this.messageRepository.listBeforeSeq(conv.getConversationId(), beforeSeq, clearedBefore, safeLimit);
   }

   public ChatMessage sendDirectMessage(String senderUid, String conversationId, String clientMsgId, String content, String msgType) {
      return this.sendMessage(senderUid, conversationId, new SendMessageRequest(clientMsgId, content, msgType), null);
   }

   public ChatMessage sendMessage(String senderUid, String conversationId, SendMessageRequest req, String apiBaseUrl) {
      if (req.getClientMsgId() == null || req.getClientMsgId().isBlank()) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "clientMsgId is required");
      }
      String msgType = (req.getMsgType() == null || req.getMsgType().isBlank()) ? "TEXT" : req.getMsgType().trim().toUpperCase(Locale.ROOT);
      if (!ALLOWED_MSG_TYPES.contains(msgType)) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Unsupported msgType: " + req.getMsgType());
      }
      String content = req.getContent() == null ? "" : req.getContent();
      if (content.length() > 4000) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Message content exceeds 4000 characters");
      }
      if ("TEXT".equals(msgType) && content.isBlank()) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Message content cannot be empty");
      }
      if ("FORWARD".equals(msgType) && (req.getForwardItemsJson() == null || req.getForwardItemsJson().isBlank())) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "forwardItemsJson is required for FORWARD messages");
      }

      Conversation conv = this.requireParticipant(senderUid, conversationId);
      boolean isGroup = "GROUP".equalsIgnoreCase(conv.getType());
      String receiverUid = null;
      List<String> recipients;
      String groupName = null;

      if (isGroup) {
         String gid = conv.getGroupId() != null ? conv.getGroupId() : conversationId.substring(6);
         Group group = this.groupRepository.findByGid(gid)
            .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Group not found"));
         if (conv.isDissolved() || group.getGroupStats() == GroupStatsEnum.DISBANDED) {
            throw new BusinessException(HttpStatus.GONE, "Group has been dissolved");
         }
         groupName = group.getGroupName();
         List<GroupMember> members = this.groupMemberRepository.listByGid(gid);
         boolean isMember = members.stream().anyMatch(m -> senderUid.equals(m.getUid()));
         if (!isMember) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "You are not a member of this group");
         }
         recipients = members.stream().map(GroupMember::getUid).toList();
      } else {
         String peerUid = conv.getParticipantIds().stream()
            .filter(id -> !id.equals(senderUid))
            .findFirst()
            .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "Invalid direct conversation"));
         this.assertActiveFriendship(senderUid, peerUid);
         receiverUid = peerUid;
         recipients = List.of(senderUid, peerUid);
      }

      // Validate and sanitize mentions
      List<String> cleanMentions = new ArrayList<>();
      if (isGroup && req.getMentionedUids() != null && !req.getMentionedUids().isEmpty()) {
         Set<String> memberSet = new LinkedHashSet<>(recipients);
         GroupMember senderMember = this.groupMemberRepository.find(conv.getGroupId(), senderUid).orElse(null);
         for (String raw : req.getMentionedUids()) {
            if (raw == null || raw.isBlank()) {
               continue;
            }
            String m = raw.trim();
            if ("ALL".equalsIgnoreCase(m)) {
               if (senderMember == null || senderMember.getRole() == GroupMemberRole.MEMBER) {
                  throw new BusinessException(HttpStatus.FORBIDDEN, "Only group owner or admin can mention @ALL");
               }
               if (!cleanMentions.contains("ALL")) {
                  cleanMentions.add("ALL");
               }
            } else if (memberSet.contains(m) && !m.equals(senderUid) && !cleanMentions.contains(m)) {
               cleanMentions.add(m);
            }
         }
      }

      ChatMessage draft = ChatMessage.builder()
         .conversationId(conversationId)
         .clientMsgId(req.getClientMsgId().trim())
         .senderUid(senderUid)
         .receiverUid(receiverUid)
         .msgType(msgType)
         .content(content)
         .forwardTitle(req.getForwardTitle())
         .forwardItemsJson(req.getForwardItemsJson())
         .build();

      // Attach rich media metadata if applicable
      if (MEDIA_MSG_TYPES.contains(msgType)) {
         if (req.getMediaId() == null || req.getMediaId().isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "mediaId is required for " + msgType + " messages");
         }
         MediaObject media = this.mediaService.requireReady(req.getMediaId().trim());
         draft.setMediaId(media.getMediaId());
         draft.setMediaUrl(this.mediaService.buildDownloadUrl(media, apiBaseUrl, false));
         if (media.getThumbnailKey() != null) {
            draft.setThumbnailUrl(this.mediaService.buildDownloadUrl(media, apiBaseUrl, true));
         }
         draft.setFileName(media.getFileName());
         draft.setMimeType(media.getMimeType());
         draft.setFileSize(media.getSizeBytes());
         draft.setMediaWidth(media.getWidth());
         draft.setMediaHeight(media.getHeight());
         draft.setMediaDurationMs(media.getDurationMs());
         if (draft.getContent().isBlank()) {
            draft.setContent(PushService.formatMessagePreview(draft));
         }
      }

      // Attach reply quote metadata if applicable
      if (req.getReplyToMsgId() != null && !req.getReplyToMsgId().isBlank()) {
         ChatMessage replyTarget = this.messageRepository.findByMsgId(conversationId, req.getReplyToMsgId().trim())
            .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "Replied message not found in this conversation"));
         draft.setReplyToMsgId(replyTarget.getMsgId());
         draft.setReplyToSeq(replyTarget.getSeq());
         draft.setReplyToSenderUid(replyTarget.getSenderUid());
         draft.setReplyToSenderName(this.resolveDisplayName(replyTarget.getSenderUid()));
         draft.setReplyToPreview(truncate(PushService.formatMessagePreview(replyTarget), 80));
      }

      String preview = PushService.formatMessagePreview(draft);
      if (preview.length() > 80) {
         preview = preview.substring(0, 80);
      }

      long now = System.currentTimeMillis();
      AppendMessageResult result = this.messageRepository.appendMessageAtomic(draft, recipients, preview, cleanMentions, now);
      ChatMessage message = result.message();
      if (!result.deduplicated()) {
         WsFrame frame = WsFrame.builder().type("NEW_MESSAGE").payload(message).build();
         for (String participantUid : recipients) {
            this.sessionRegistry.sendToUser(participantUid, frame);
         }
         if (isGroup) {
            this.pushService.notifyGroupMessage(senderUid, groupName, recipients, message, cleanMentions);
         } else if (receiverUid != null) {
            this.pushService.notifyNewMessage(senderUid, receiverUid, message);
         }
      }
      return message;
   }

   public ChatMessage recallMessage(String callerUid, String conversationId, String msgId) {
      Conversation conv = this.requireParticipant(callerUid, conversationId);
      ChatMessage target = this.messageRepository.findByMsgId(conversationId, msgId)
         .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Message not found"));
      if (target.isRecalled()) {
         return target;
      }
      if ("SYSTEM".equalsIgnoreCase(target.getMsgType())) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Cannot recall system messages");
      }

      long now = System.currentTimeMillis();
      boolean isSender = callerUid.equals(target.getSenderUid());
      boolean allowed = false;
      String recallText;

      if (isSender) {
         if (now - target.getCreatedAt() <= this.recallWindowMs) {
            allowed = true;
            recallText = this.resolveDisplayName(callerUid) + " 撤回了一条消息";
         } else {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Recall window has expired");
         }
      } else if ("GROUP".equalsIgnoreCase(conv.getType()) && conv.getGroupId() != null) {
         GroupMember callerMember = this.groupMemberRepository.find(conv.getGroupId(), callerUid)
            .orElseThrow(() -> new BusinessException(HttpStatus.FORBIDDEN, "Not a group member"));
         GroupMember targetMember = this.groupMemberRepository.find(conv.getGroupId(), target.getSenderUid()).orElse(null);
         boolean callerIsOwner = callerMember.getRole() == GroupMemberRole.OWNER;
         boolean callerIsAdmin = callerMember.getRole() == GroupMemberRole.ADMIN;
         boolean targetIsMember = targetMember == null || targetMember.getRole() == GroupMemberRole.MEMBER;
         boolean targetIsAdmin = targetMember != null && targetMember.getRole() == GroupMemberRole.ADMIN;
         if (callerIsOwner && (targetIsMember || targetIsAdmin)) {
            allowed = true;
         } else if (callerIsAdmin && targetIsMember) {
            allowed = true;
         }
         recallText = "管理员 " + this.resolveDisplayName(callerUid) + " 撤回了一条消息";
      } else {
         recallText = "";
      }

      if (!allowed) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "You do not have permission to recall this message");
      }

      ChatMessage updated = this.messageRepository.markRecalled(conversationId, msgId, callerUid, recallText, now);
      WsFrame frame = WsFrame.builder().type("MESSAGE_RECALLED").payload(Map.of(
         "conversationId", conversationId,
         "msgId", updated.getMsgId(),
         "seq", updated.getSeq(),
         "recalledByUid", callerUid,
         "recalledAt", now,
         "content", recallText
      )).build();
      for (String participantUid : this.resolveCurrentParticipants(conv)) {
         this.sessionRegistry.sendToUser(participantUid, frame);
      }
      return updated;
   }

   public List<ChatMessage> forwardMessages(String senderUid, ForwardMessagesRequest req, String apiBaseUrl) {
      String mode = req.getMode() == null ? "" : req.getMode().trim().toUpperCase(Locale.ROOT);
      if (!"SINGLE".equals(mode) && !"MERGED".equals(mode)) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "mode must be SINGLE or MERGED");
      }
      Conversation source = this.requireParticipant(senderUid, req.getSourceConversationId());
      List<ChatMessage> sourceMsgs = this.messageRepository.findByMsgIds(req.getSourceConversationId(), req.getMessageIds());
      if (sourceMsgs.isEmpty()) {
         throw new BusinessException(HttpStatus.NOT_FOUND, "No matching messages found to forward");
      }
      for (ChatMessage m : sourceMsgs) {
         if (m.isRecalled()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Cannot forward recalled messages");
         }
      }

      String mergedTitle = (req.getTitle() != null && !req.getTitle().isBlank())
         ? req.getTitle().trim()
         : ("GROUP".equalsIgnoreCase(source.getType()) ? "群聊的聊天记录" : "聊天记录");
      String mergedJson = null;
      String mergedSummary = "";
      if ("MERGED".equals(mode)) {
         try {
            List<Map<String, Object>> items = new ArrayList<>(sourceMsgs.size());
            List<String> previewLines = new ArrayList<>();
            for (ChatMessage m : sourceMsgs) {
               String senderName = this.resolveDisplayName(m.getSenderUid());
               String linePreview = PushService.formatMessagePreview(m);
               Map<String, Object> item = new LinkedHashMap<>();
               item.put("msgId", m.getMsgId());
               item.put("senderUid", m.getSenderUid());
               item.put("senderName", senderName);
               item.put("msgType", m.getMsgType());
               item.put("content", m.getContent());
               item.put("mediaUrl", m.getMediaUrl());
               item.put("thumbnailUrl", m.getThumbnailUrl());
               item.put("fileName", m.getFileName());
               item.put("mimeType", m.getMimeType());
               item.put("fileSize", m.getFileSize());
               item.put("mediaDurationMs", m.getMediaDurationMs());
               item.put("createdAt", m.getCreatedAt());
               items.add(item);
               if (previewLines.size() < 3) {
                  previewLines.add(senderName + ": " + truncate(linePreview, 40));
               }
            }
            mergedJson = this.objectMapper.writeValueAsString(items);
            mergedSummary = String.join("\n", previewLines);
         } catch (Exception e) {
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to serialize merged forward items", e);
         }
      }

      List<ChatMessage> sent = new ArrayList<>();
      Set<String> uniqueTargets = new LinkedHashSet<>(req.getTargetConversationIds());
      for (String targetCid : uniqueTargets) {
         if ("SINGLE".equals(mode)) {
            for (ChatMessage m : sourceMsgs) {
               SendMessageRequest sendReq = SendMessageRequest.builder()
                  .clientMsgId("fwd_" + UUID.randomUUID().toString().replace("-", ""))
                  .msgType(m.getMsgType())
                  .content(m.getContent())
                  .mediaId(m.getMediaId())
                  .forwardTitle(m.getForwardTitle())
                  .forwardItemsJson(m.getForwardItemsJson())
                  .build();
               sent.add(this.sendMessage(senderUid, targetCid, sendReq, apiBaseUrl));
            }
         } else {
            SendMessageRequest sendReq = SendMessageRequest.builder()
               .clientMsgId("fwdm_" + UUID.randomUUID().toString().replace("-", ""))
               .msgType("FORWARD")
               .content(mergedSummary)
               .forwardTitle(mergedTitle)
               .forwardItemsJson(mergedJson)
               .build();
            sent.add(this.sendMessage(senderUid, targetCid, sendReq, apiBaseUrl));
         }
      }
      return sent;
   }

   public UserConversation markRead(String uid, String conversationId, long readSeq) {
      Conversation conv = this.requireParticipant(uid, conversationId);
      UserConversation updated = this.conversationRepository.markRead(uid, conv.getConversationId(), readSeq);
      WsFrame frame = WsFrame.builder()
         .type("READ_RECEIPT")
         .payload(Map.of("conversationId", conv.getConversationId(), "readerUid", uid, "readSeq", updated.getLastReadSeq()))
         .build();
      for (String participantUid : this.resolveCurrentParticipants(conv)) {
         if (!participantUid.equals(uid)) {
            this.sessionRegistry.sendToUser(participantUid, frame);
         }
      }
      return updated;
   }

   public Map<String, Long> getReadState(String callerUid, String conversationId) {
      Conversation conv = this.requireParticipant(callerUid, conversationId);
      Map<String, Long> state = new LinkedHashMap<>();
      for (UserConversation uc : this.conversationRepository.listByConversation(conv.getConversationId())) {
         state.put(uc.getUid(), uc.getLastReadSeq());
      }
      return state;
   }

   public MessageReadReceiptVO getMessageReaders(String callerUid, String conversationId, long seq) {
      Conversation conv = this.requireParticipant(callerUid, conversationId);
      List<String> participants = this.resolveCurrentParticipants(conv);
      Map<String, Long> readSeqByUid = new LinkedHashMap<>();
      for (UserConversation uc : this.conversationRepository.listByConversation(conv.getConversationId())) {
         readSeqByUid.put(uc.getUid(), uc.getLastReadSeq());
      }

      List<UserVO> readMembers = new ArrayList<>();
      List<UserVO> unreadMembers = new ArrayList<>();
      for (String uid : participants) {
         if (uid.equals(callerUid)) {
            continue;
         }
         UserVO vo = this.userRepository.findByUid(uid)
            .map(u -> UserVO.of(u, this.sessionRegistry.isOnline(uid)))
            .orElse(UserVO.builder().uid(uid).nickName(uid).build());
         long rSeq = readSeqByUid.getOrDefault(uid, 0L);
         if (rSeq >= seq) {
            readMembers.add(vo);
         } else {
            unreadMembers.add(vo);
         }
      }
      return MessageReadReceiptVO.builder()
         .conversationId(conv.getConversationId())
         .seq(seq)
         .readCount(readMembers.size())
         .totalRecipients(readMembers.size() + unreadMembers.size())
         .readMembers(readMembers)
         .unreadMembers(unreadMembers)
         .build();
   }

   public ConversationVO setPinned(String uid, String conversationId, boolean pinned) {
      this.requireParticipant(uid, conversationId);
      UserConversation updated = this.conversationRepository.setPinned(uid, conversationId, pinned, System.currentTimeMillis());
      return this.toConversationVO(uid, updated);
   }

   public ConversationVO clearHistory(String uid, String conversationId) {
      this.requireParticipant(uid, conversationId);
      UserConversation updated = this.conversationRepository.clearHistory(uid, conversationId, System.currentTimeMillis());
      return this.toConversationVO(uid, updated);
   }

   public void deleteConversation(String uid, String conversationId, boolean clearHistory) {
      this.conversationRepository.hideConversation(uid, conversationId, clearHistory, System.currentTimeMillis());
   }

   public void relayTyping(String senderUid, String conversationId, boolean typing) {
      Conversation conv = this.requireParticipant(senderUid, conversationId);
      String nick = this.resolveDisplayName(senderUid);
      WsFrame frame = WsFrame.builder().type("TYPING").payload(Map.of(
         "conversationId", conv.getConversationId(),
         "uid", senderUid,
         "nickName", nick,
         "typing", typing,
         "timestamp", System.currentTimeMillis()
      )).build();
      for (String participantUid : this.resolveCurrentParticipants(conv)) {
         if (!participantUid.equals(senderUid)) {
            this.sessionRegistry.sendToUser(participantUid, frame);
         }
      }
   }

   private List<String> resolveCurrentParticipants(Conversation conv) {
      if ("GROUP".equalsIgnoreCase(conv.getType()) && conv.getGroupId() != null) {
         List<GroupMember> members = this.groupMemberRepository.listByGid(conv.getGroupId());
         if (!members.isEmpty()) {
            return members.stream().map(GroupMember::getUid).toList();
         }
      }
      return conv.getParticipantIds() == null ? List.of() : conv.getParticipantIds();
   }

   private Conversation requireParticipant(String uid, String conversationId) {
      Conversation conv = this.conversationRepository.findById(conversationId)
         .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Conversation not found"));
      if ("GROUP".equalsIgnoreCase(conv.getType()) && conv.getGroupId() != null) {
         if (this.groupMemberRepository.find(conv.getGroupId(), uid).isPresent()) {
            return conv;
         }
      }
      if (conv.getParticipantIds() != null && conv.getParticipantIds().contains(uid)) {
         return conv;
      }
      throw new BusinessException(HttpStatus.FORBIDDEN, "Not a participant of this conversation");
   }

   private void assertActiveFriendship(String uidA, String uidB) {
      Optional<Contact> cA = this.contactRepository.find(uidA, uidB);
      Optional<Contact> cB = this.contactRepository.find(uidB, uidA);
      if (cA.isPresent() && cA.get().getStatus() == ContactStatusEnum.BLACKLISTED) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "You have blocked this user");
      }
      if (cB.isPresent() && cB.get().getStatus() == ContactStatusEnum.BLACKLISTED) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "You cannot send messages to this user");
      }
      if (cA.isEmpty() || cA.get().getStatus() != ContactStatusEnum.NORMAL) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "You are not friends with this user");
      }
      if (cB.isEmpty() || cB.get().getStatus() != ContactStatusEnum.NORMAL) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "The recipient is no longer your friend");
      }
   }

   private ConversationVO toConversationVO(String uid, UserConversation uc) {
      boolean isGroup = "GROUP".equalsIgnoreCase(uc.getType());
      if (isGroup) {
         String gid = uc.getGroupId() != null ? uc.getGroupId() : (uc.getConversationId().startsWith("group_") ? uc.getConversationId().substring(6) : null);
         Group group = gid == null ? null : this.groupRepository.findByGid(gid).orElse(null);
         int memberCount = gid == null ? 0 : this.groupMemberRepository.listByGid(gid).size();
         boolean dissolved = group != null && group.getGroupStats() == GroupStatsEnum.DISBANDED;
         return ConversationVO.builder()
            .conversationId(uc.getConversationId())
            .type("GROUP")
            .groupId(gid)
            .groupName(group == null ? gid : group.getGroupName())
            .groupAvatarUrl(group == null ? null : group.getAvatarUrl())
            .memberCount(memberCount)
            .dissolved(dissolved)
            .unreadCount(uc.getUnreadCount())
            .lastReadSeq(uc.getLastReadSeq())
            .lastSeq(uc.getLastSeq())
            .lastMessagePreview(uc.getLastMessagePreview())
            .lastMessageSenderUid(uc.getLastMessageSenderUid())
            .lastMessageTime(uc.getLastMessageTime())
            .pinned(uc.isPinned())
            .pinnedAt(uc.getPinnedAt())
            .mentionCount(uc.getMentionCount())
            .build();
      }
      String peerUid = uc.getPeerUid();
      User peer = peerUid == null ? null : this.userRepository.findByUid(peerUid).orElse(null);
      String remark = peerUid == null ? null : this.contactRepository.find(uid, peerUid).map(Contact::getRemark).orElse(null);
      long peerLastRead = peerUid == null ? 0L : this.conversationRepository.findUserConversation(peerUid, uc.getConversationId())
         .map(UserConversation::getLastReadSeq).orElse(0L);
      return ConversationVO.builder()
         .conversationId(uc.getConversationId())
         .type("DIRECT")
         .peerUid(peerUid)
         .peer(peer == null ? null : UserVO.of(peer, this.sessionRegistry.isOnline(peerUid)))
         .peerRemark(remark)
         .unreadCount(uc.getUnreadCount())
         .lastReadSeq(uc.getLastReadSeq())
         .peerLastReadSeq(peerLastRead)
         .lastSeq(uc.getLastSeq())
         .lastMessagePreview(uc.getLastMessagePreview())
         .lastMessageSenderUid(uc.getLastMessageSenderUid())
         .lastMessageTime(uc.getLastMessageTime())
         .pinned(uc.isPinned())
         .pinnedAt(uc.getPinnedAt())
         .mentionCount(uc.getMentionCount())
         .build();
   }

   private String resolveDisplayName(String uid) {
      return this.userRepository.findByUid(uid)
         .map(User::getNickName)
         .filter(n -> n != null && !n.isBlank())
         .orElse(uid);
   }

   private static String truncate(String s, int maxLen) {
      if (s == null) {
         return "";
      }
      return s.length() > maxLen ? s.substring(0, maxLen) + "…" : s;
   }
}
