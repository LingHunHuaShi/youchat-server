package com.zzh.youchatbackend.module.chat.service;

import com.zzh.youchatbackend.common.entity.po.User;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.AppendMessageResult;
import com.zzh.youchatbackend.common.storage.ContactRepository;
import com.zzh.youchatbackend.common.storage.ConversationRepository;
import com.zzh.youchatbackend.common.storage.MessageRepository;
import com.zzh.youchatbackend.common.storage.UserRepository;
import com.zzh.youchatbackend.module.chat.entity.enums.ContactStatusEnum;
import com.zzh.youchatbackend.module.chat.entity.po.ChatMessage;
import com.zzh.youchatbackend.module.chat.entity.po.Contact;
import com.zzh.youchatbackend.module.chat.entity.po.Conversation;
import com.zzh.youchatbackend.module.chat.entity.po.UserConversation;
import com.zzh.youchatbackend.module.chat.entity.vo.ConversationVO;
import com.zzh.youchatbackend.module.common.entity.vo.UserVO;
import com.zzh.youchatbackend.module.push.service.PushService;
import com.zzh.youchatbackend.module.ws.WebSocketSessionRegistry;
import com.zzh.youchatbackend.module.ws.WsFrame;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class ChatService {
   private final ConversationRepository conversationRepository;
   private final MessageRepository messageRepository;
   private final ContactRepository contactRepository;
   private final UserRepository userRepository;
   private final WebSocketSessionRegistry sessionRegistry;
   private final PushService pushService;

   public ChatService(
      ConversationRepository conversationRepository,
      MessageRepository messageRepository,
      ContactRepository contactRepository,
      UserRepository userRepository,
      WebSocketSessionRegistry sessionRegistry,
      PushService pushService
   ) {
      this.conversationRepository = conversationRepository;
      this.messageRepository = messageRepository;
      this.contactRepository = contactRepository;
      this.userRepository = userRepository;
      this.sessionRegistry = sessionRegistry;
      this.pushService = pushService;
   }

   public List<ConversationVO> listConversations(String uid) {
      return this.conversationRepository.listByUser(uid).stream().map(uc -> this.toConversationVO(uc, uc.getPeerUid())).toList();
   }

   public ConversationVO openDirectConversation(String uid, String peerUid) {
      if (uid.equals(peerUid)) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Cannot start conversation with yourself");
      } else {
         this.assertActiveFriendship(uid, peerUid);
         Conversation conv = this.conversationRepository.getOrCreateDirect(uid, peerUid);
         return this.conversationRepository
            .listByUser(uid)
            .stream()
            .filter(uc -> conv.getConversationId().equals(uc.getConversationId()))
            .findFirst()
            .map(uc -> this.toConversationVO(uc, peerUid))
            .orElseGet(
               () -> ConversationVO.builder()
                     .conversationId(conv.getConversationId())
                     .type(conv.getType())
                     .peerUid(peerUid)
                     .peer(this.userRepository.findByUid(peerUid).map(u -> UserVO.of(u, this.sessionRegistry.isOnline(peerUid))).orElse(null))
                     .lastSeq(conv.getLastSeq())
                     .lastMessagePreview(conv.getLastMessagePreview())
                     .lastMessageSenderUid(conv.getLastMessageSenderUid())
                     .lastMessageTime(conv.getLastMessageTime())
                     .build()
            );
      }
   }

   public List<ChatMessage> listMessages(String uid, String conversationId, Long afterSeq, Long beforeSeq, int limit) {
      Conversation conv = this.requireParticipant(uid, conversationId);
      int safeLimit = Math.max(1, Math.min(limit, 100));
      return afterSeq != null
         ? this.messageRepository.listAfterSeq(conv.getConversationId(), afterSeq, safeLimit)
         : this.messageRepository.listBeforeSeq(conv.getConversationId(), beforeSeq, safeLimit);
   }

   public ChatMessage sendDirectMessage(String senderUid, String conversationId, String clientMsgId, String content, String msgType) {
      if (clientMsgId == null || clientMsgId.isBlank()) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "clientMsgId is required");
      } else if (content != null && !content.isBlank()) {
         if (content.length() > 4000) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Message content exceeds 4000 characters");
         } else {
            Conversation conv = this.requireParticipant(senderUid, conversationId);
            String peerUid = conv.getParticipantIds()
               .stream()
               .filter(id -> !id.equals(senderUid))
               .findFirst()
               .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "Invalid direct conversation"));
            this.assertActiveFriendship(senderUid, peerUid);
            String effectiveType = msgType != null && !msgType.isBlank() ? msgType.trim().toUpperCase() : "TEXT";
            long now = System.currentTimeMillis();
            AppendMessageResult result = this.messageRepository
               .appendDirectMessageAtomic(conversationId, senderUid, peerUid, clientMsgId.trim(), effectiveType, content, now);
            ChatMessage message = result.message();
            if (!result.deduplicated()) {
               WsFrame frame = WsFrame.builder().type("NEW_MESSAGE").payload(message).build();
               this.sessionRegistry.sendToUser(peerUid, frame);
               this.sessionRegistry.sendToUser(senderUid, frame);
               this.pushService.notifyNewMessage(senderUid, peerUid, message);
            }

            return message;
         }
      } else {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Message content cannot be empty");
      }
   }

   public UserConversation markRead(String uid, String conversationId, long readSeq) {
      Conversation conv = this.requireParticipant(uid, conversationId);
      UserConversation updated = this.conversationRepository.markRead(uid, conv.getConversationId(), readSeq);
      String peerUid = conv.getParticipantIds().stream().filter(id -> !id.equals(uid)).findFirst().orElse(null);
      if (peerUid != null) {
         this.sessionRegistry
            .sendToUser(
               peerUid,
               WsFrame.builder()
                  .type("READ_RECEIPT")
                  .payload(Map.of("conversationId", conv.getConversationId(), "readerUid", uid, "readSeq", updated.getLastReadSeq()))
                  .build()
            );
      }

      return updated;
   }

   private Conversation requireParticipant(String uid, String conversationId) {
      Conversation conv = this.conversationRepository
         .findById(conversationId)
         .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Conversation not found"));
      if (conv.getParticipantIds() != null && conv.getParticipantIds().contains(uid)) {
         return conv;
      } else {
         throw new BusinessException(HttpStatus.FORBIDDEN, "Not a participant of this conversation");
      }
   }

   private void assertActiveFriendship(String uidA, String uidB) {
      Optional<Contact> cA = this.contactRepository.find(uidA, uidB);
      Optional<Contact> cB = this.contactRepository.find(uidB, uidA);
      if (cA.isEmpty() || cA.get().getStatus() != ContactStatusEnum.NORMAL) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "You are not friends with this user");
      } else if (cB.isEmpty() || cB.get().getStatus() != ContactStatusEnum.NORMAL) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "The recipient is no longer your friend");
      }
   }

   private ConversationVO toConversationVO(UserConversation uc, String peerUid) {
      User peer = peerUid == null ? null : this.userRepository.findByUid(peerUid).orElse(null);
      return ConversationVO.builder()
         .conversationId(uc.getConversationId())
         .type(uc.getType())
         .peerUid(peerUid)
         .peer(peer == null ? null : UserVO.of(peer, this.sessionRegistry.isOnline(peerUid)))
         .unreadCount(uc.getUnreadCount())
         .lastReadSeq(uc.getLastReadSeq())
         .lastSeq(uc.getLastSeq())
         .lastMessagePreview(uc.getLastMessagePreview())
         .lastMessageSenderUid(uc.getLastMessageSenderUid())
         .lastMessageTime(uc.getLastMessageTime())
         .build();
   }
}
