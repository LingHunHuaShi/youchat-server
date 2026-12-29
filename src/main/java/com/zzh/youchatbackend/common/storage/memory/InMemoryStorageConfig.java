package com.zzh.youchatbackend.common.storage.memory;

import com.zzh.youchatbackend.common.entity.enums.UniqueUidStatusEnum;
import com.zzh.youchatbackend.common.entity.po.Group;
import com.zzh.youchatbackend.common.entity.po.UniqueUid;
import com.zzh.youchatbackend.common.entity.po.User;
import com.zzh.youchatbackend.common.entity.query.GroupQuery;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.AppendMessageResult;
import com.zzh.youchatbackend.common.storage.ContactApplyRepository;
import com.zzh.youchatbackend.common.storage.ContactRepository;
import com.zzh.youchatbackend.common.storage.ConversationRepository;
import com.zzh.youchatbackend.common.storage.GroupRepository;
import com.zzh.youchatbackend.common.storage.MessageRepository;
import com.zzh.youchatbackend.common.storage.RefreshTokenRecord;
import com.zzh.youchatbackend.common.storage.RefreshTokenRepository;
import com.zzh.youchatbackend.common.storage.RsaKeyPairRecord;
import com.zzh.youchatbackend.common.storage.SystemConfigRepository;
import com.zzh.youchatbackend.common.storage.UniqueUidRepository;
import com.zzh.youchatbackend.common.storage.UserRepository;
import com.zzh.youchatbackend.module.chat.entity.enums.ContactApplyStatusEnum;
import com.zzh.youchatbackend.module.chat.entity.po.ChatMessage;
import com.zzh.youchatbackend.module.chat.entity.po.Contact;
import com.zzh.youchatbackend.module.chat.entity.po.ContactApply;
import com.zzh.youchatbackend.module.chat.entity.po.Conversation;
import com.zzh.youchatbackend.module.chat.entity.po.UserConversation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;

@Configuration
@ConditionalOnProperty(
   name = {"youchat.storage.type"},
   havingValue = "memory"
)
public class InMemoryStorageConfig {
   private final ConcurrentHashMap<String, User> users = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<String, UniqueUid> uniqueUids = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<String, Group> groups = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<String, Contact> contacts = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<Long, ContactApply> applies = new ConcurrentHashMap<>();
   private final AtomicLong applySeq = new AtomicLong(1L);
   private final ConcurrentHashMap<String, Conversation> conversations = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<String, UserConversation> userConversations = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<String, List<ChatMessage>> messagesByConv = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<String, ChatMessage> dedupMessages = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<String, RefreshTokenRecord> refreshTokens = new ConcurrentHashMap<>();
   private final AtomicReference<RsaKeyPairRecord> rsaKeyPair = new AtomicReference<>();

   private String key(String a, String b) {
      return a + "::" + b;
   }

   @Bean
   public UserRepository userRepository() {
      return new UserRepository() {
         @Override
         public Optional<User> findByUid(String uid) {
            return uid == null ? Optional.empty() : Optional.ofNullable(InMemoryStorageConfig.this.users.get(uid));
         }

         @Override
         public Optional<User> findByEmail(String email) {
            if (email == null) {
               return Optional.empty();
            } else {
               String lower = email.trim().toLowerCase(Locale.ROOT);
               return InMemoryStorageConfig.this.users
                  .values()
                  .stream()
                  .filter(u -> u.getEmail() != null && u.getEmail().trim().toLowerCase(Locale.ROOT).equals(lower))
                  .findFirst();
            }
         }

         @Override
         public User save(User user) {
            InMemoryStorageConfig.this.users.put(user.getUid(), InMemoryStorageConfig.copyUser(user));
            return InMemoryStorageConfig.copyUser(user);
         }

         @Override
         public User update(User user) {
            InMemoryStorageConfig.this.users.put(user.getUid(), InMemoryStorageConfig.copyUser(user));
            return InMemoryStorageConfig.copyUser(user);
         }

         @Override
         public List<User> search(String keyword, int limit) {
            if (keyword != null && !keyword.isBlank()) {
               String lower = keyword.trim().toLowerCase(Locale.ROOT);
               return InMemoryStorageConfig.this.users
                  .values()
                  .stream()
                  .filter(
                     u -> u.getUid() != null && u.getUid().toLowerCase(Locale.ROOT).contains(lower)
                           || u.getEmail() != null && u.getEmail().toLowerCase(Locale.ROOT).contains(lower)
                           || u.getNickName() != null && u.getNickName().toLowerCase(Locale.ROOT).contains(lower)
                  )
                  .limit((long)limit)
                  .map(InMemoryStorageConfig::copyUser)
                  .toList();
            } else {
               return List.of();
            }
         }

         @Override
         public List<User> findAll() {
            return InMemoryStorageConfig.this.users.values().stream().map(InMemoryStorageConfig::copyUser).toList();
         }
      };
   }

   @Bean
   public UniqueUidRepository uniqueUidRepository() {
      return new UniqueUidRepository() {
         @Override
         public Optional<UniqueUid> findByEmail(String email) {
            return email == null ? Optional.empty() : Optional.ofNullable(InMemoryStorageConfig.this.uniqueUids.get(email.trim().toLowerCase(Locale.ROOT)));
         }

         @Override
         public void markInUse(String email) {
            UniqueUid u = InMemoryStorageConfig.this.uniqueUids.get(email.trim().toLowerCase(Locale.ROOT));
            if (u != null) {
               u.setStatus(UniqueUidStatusEnum.IN_USE);
            }
         }
      };
   }

   @Bean
   public GroupRepository groupRepository() {
      return new GroupRepository() {
         @Override
         public Optional<Group> findByGid(String gid) {
            return gid == null ? Optional.empty() : Optional.ofNullable(InMemoryStorageConfig.this.groups.get(gid));
         }

         @Override
         public List<Group> findByOwnerUid(String ownerUid) {
            return InMemoryStorageConfig.this.groups.values().stream().filter(g -> Objects.equals(g.getOwnerUid(), ownerUid)).toList();
         }

         @Override
         public List<Group> findList(GroupQuery query) {
            return InMemoryStorageConfig.this.groups
               .values()
               .stream()
               .filter(g -> query == null || query.getGid() == null || query.getGid().equals(g.getGid()))
               .filter(g -> query == null || query.getOwnerUid() == null || query.getOwnerUid().equals(g.getOwnerUid()))
               .filter(g -> query == null || query.getGroupName() == null || query.getGroupName().equals(g.getGroupName()))
               .toList();
         }

         @Override
         public Group save(Group group) {
            InMemoryStorageConfig.this.groups.put(group.getGid(), group);
            return group;
         }

         @Override
         public Group update(Group group) {
            InMemoryStorageConfig.this.groups.put(group.getGid(), group);
            return group;
         }

         @Override
         public void deleteByGid(String gid) {
            InMemoryStorageConfig.this.groups.remove(gid);
         }
      };
   }

   @Bean
   public ContactRepository contactRepository() {
      return new ContactRepository() {
         @Override
         public Optional<Contact> find(String uid, String contactId) {
            return Optional.ofNullable(InMemoryStorageConfig.this.contacts.get(InMemoryStorageConfig.this.key(uid, contactId)));
         }

         @Override
         public List<Contact> listByUid(String uid) {
            return InMemoryStorageConfig.this.contacts.values().stream().filter(c -> uid.equals(c.getUid())).toList();
         }

         @Override
         public Contact upsert(Contact contact) {
            InMemoryStorageConfig.this.contacts.put(InMemoryStorageConfig.this.key(contact.getUid(), contact.getContactId()), contact);
            return contact;
         }

         @Override
         public void delete(String uid, String contactId) {
            InMemoryStorageConfig.this.contacts.remove(InMemoryStorageConfig.this.key(uid, contactId));
         }
      };
   }

   @Bean
   public ContactApplyRepository contactApplyRepository() {
      return new ContactApplyRepository() {
         @Override
         public ContactApply save(ContactApply apply) {
            if (apply.getApplyId() == null) {
               apply.setApplyId(InMemoryStorageConfig.this.applySeq.getAndIncrement());
            }

            InMemoryStorageConfig.this.applies.put(apply.getApplyId(), apply);
            return apply;
         }

         @Override
         public Optional<ContactApply> findById(long applyId) {
            return Optional.ofNullable(InMemoryStorageConfig.this.applies.get(applyId));
         }

         @Override
         public Optional<ContactApply> findPending(String applicantId, String contactId) {
            return InMemoryStorageConfig.this.applies
               .values()
               .stream()
               .filter(a -> applicantId.equals(a.getApplicantId()) && contactId.equals(a.getContactId()))
               .filter(a -> a.getStatus() == ContactApplyStatusEnum.NOT_OPERATED)
               .findFirst();
         }

         @Override
         public List<ContactApply> listIncoming(String contactId) {
            return InMemoryStorageConfig.this.applies
               .values()
               .stream()
               .filter(a -> contactId.equals(a.getContactId()))
               .sorted(Comparator.comparing(ContactApply::getApplyTime, Comparator.nullsLast(Comparator.reverseOrder())))
               .toList();
         }

         @Override
         public List<ContactApply> listOutgoing(String applicantId) {
            return InMemoryStorageConfig.this.applies
               .values()
               .stream()
               .filter(a -> applicantId.equals(a.getApplicantId()))
               .sorted(Comparator.comparing(ContactApply::getApplyTime, Comparator.nullsLast(Comparator.reverseOrder())))
               .toList();
         }

         @Override
         public ContactApply updateStatus(long applyId, ContactApplyStatusEnum status, String operatorId) {
            ContactApply apply = InMemoryStorageConfig.this.applies.get(applyId);
            if (apply == null) {
               throw new BusinessException(HttpStatus.NOT_FOUND, "Friend request not found");
            } else {
               apply.setStatus(status);
               apply.setOperatorId(operatorId);
               return apply;
            }
         }
      };
   }

   @Bean
   public ConversationRepository conversationRepository() {
      return new ConversationRepository() {
         @Override
         public Optional<Conversation> findById(String conversationId) {
            return Optional.ofNullable(InMemoryStorageConfig.this.conversations.get(conversationId));
         }

         @Override
         public synchronized Conversation getOrCreateDirect(String uidA, String uidB) {
            String cid = Conversation.directConversationId(uidA, uidB);
            long now = System.currentTimeMillis();
            Conversation conv = InMemoryStorageConfig.this.conversations
               .computeIfAbsent(
                  cid,
                  id -> {
                     List<String> parts = new ArrayList<>(Arrays.asList(uidA, uidB));
                     Collections.sort(parts);
                     return Conversation.builder()
                        .conversationId(id)
                        .type("DIRECT")
                        .participantIds(parts)
                        .lastSeq(0L)
                        .lastMessagePreview("")
                        .lastMessageTime(0L)
                        .createdAt(now)
                        .updatedAt(now)
                        .build();
                  }
               );
            InMemoryStorageConfig.this.userConversations
               .computeIfAbsent(
                  InMemoryStorageConfig.this.key(uidA, cid),
                  k -> UserConversation.builder()
                        .uid(uidA)
                        .conversationId(cid)
                        .peerUid(uidB)
                        .type("DIRECT")
                        .unreadCount(0)
                        .lastReadSeq(0L)
                        .lastSeq(conv.getLastSeq())
                        .lastMessagePreview(conv.getLastMessagePreview())
                        .lastMessageSenderUid(conv.getLastMessageSenderUid())
                        .lastMessageTime(conv.getLastMessageTime())
                        .updatedAt(now)
                        .build()
               );
            InMemoryStorageConfig.this.userConversations
               .computeIfAbsent(
                  InMemoryStorageConfig.this.key(uidB, cid),
                  k -> UserConversation.builder()
                        .uid(uidB)
                        .conversationId(cid)
                        .peerUid(uidA)
                        .type("DIRECT")
                        .unreadCount(0)
                        .lastReadSeq(0L)
                        .lastSeq(conv.getLastSeq())
                        .lastMessagePreview(conv.getLastMessagePreview())
                        .lastMessageSenderUid(conv.getLastMessageSenderUid())
                        .lastMessageTime(conv.getLastMessageTime())
                        .updatedAt(now)
                        .build()
               );
            return conv;
         }

         @Override
         public List<UserConversation> listByUser(String uid) {
            return InMemoryStorageConfig.this.userConversations
               .values()
               .stream()
               .filter(uc -> uid.equals(uc.getUid()))
               .sorted(
                  Comparator.comparingLong(UserConversation::getLastMessageTime)
                     .reversed()
                     .thenComparing(Comparator.comparingLong(UserConversation::getUpdatedAt).reversed())
               )
               .toList();
         }

         @Override
         public synchronized UserConversation markRead(String uid, String conversationId, long readSeq) {
            UserConversation uc = InMemoryStorageConfig.this.userConversations.get(InMemoryStorageConfig.this.key(uid, conversationId));
            if (uc == null) {
               throw new BusinessException(HttpStatus.NOT_FOUND, "Conversation not found");
            } else {
               long effective = Math.min(Math.max(uc.getLastReadSeq(), readSeq), uc.getLastSeq());
               uc.setLastReadSeq(effective);
               uc.setUnreadCount(effective >= uc.getLastSeq() ? 0 : (int)Math.min((long)uc.getUnreadCount(), uc.getLastSeq() - effective));
               uc.setUpdatedAt(System.currentTimeMillis());
               return uc;
            }
         }
      };
   }

   @Bean
   public MessageRepository messageRepository() {
      return new MessageRepository() {
         @Override
         public synchronized AppendMessageResult appendDirectMessageAtomic(
            String conversationId, String senderUid, String receiverUid, String clientMsgId, String msgType, String content, long nowMs
         ) {
            String dedupKey = conversationId + "::" + senderUid + "::" + clientMsgId;
            ChatMessage existing = InMemoryStorageConfig.this.dedupMessages.get(dedupKey);
            if (existing != null) {
               return new AppendMessageResult(existing, true);
            } else {
               Conversation conv = InMemoryStorageConfig.this.conversations.computeIfAbsent(conversationId, id -> {
                  List<String> parts = new ArrayList<>(Arrays.asList(senderUid, receiverUid));
                  Collections.sort(parts);
                  return Conversation.builder().conversationId(id).type("DIRECT").participantIds(parts).lastSeq(0L).createdAt(nowMs).updatedAt(nowMs).build();
               });
               long nextSeq = conv.getLastSeq() + 1L;
               String preview = content == null ? "" : (content.length() <= 60 ? content : content.substring(0, 60));
               ChatMessage msg = ChatMessage.builder()
                  .msgId(UUID.randomUUID().toString())
                  .conversationId(conversationId)
                  .seq(nextSeq)
                  .clientMsgId(clientMsgId)
                  .senderUid(senderUid)
                  .receiverUid(receiverUid)
                  .msgType(msgType)
                  .content(content)
                  .createdAt(nowMs)
                  .build();
               InMemoryStorageConfig.this.messagesByConv.computeIfAbsent(conversationId, k -> new ArrayList<>()).add(msg);
               InMemoryStorageConfig.this.dedupMessages.put(dedupKey, msg);
               conv.setLastSeq(nextSeq);
               conv.setLastMessagePreview(preview);
               conv.setLastMessageSenderUid(senderUid);
               conv.setLastMessageTime(nowMs);
               conv.setUpdatedAt(nowMs);
               UserConversation sUc = InMemoryStorageConfig.this.userConversations
                  .computeIfAbsent(
                     InMemoryStorageConfig.this.key(senderUid, conversationId),
                     k -> UserConversation.builder().uid(senderUid).conversationId(conversationId).peerUid(receiverUid).type("DIRECT").build()
                  );
               sUc.setLastSeq(nextSeq);
               sUc.setLastReadSeq(nextSeq);
               sUc.setUnreadCount(0);
               sUc.setLastMessagePreview(preview);
               sUc.setLastMessageSenderUid(senderUid);
               sUc.setLastMessageTime(nowMs);
               sUc.setUpdatedAt(nowMs);
               UserConversation rUc = InMemoryStorageConfig.this.userConversations
                  .computeIfAbsent(
                     InMemoryStorageConfig.this.key(receiverUid, conversationId),
                     k -> UserConversation.builder().uid(receiverUid).conversationId(conversationId).peerUid(senderUid).type("DIRECT").build()
                  );
               rUc.setLastSeq(nextSeq);
               rUc.setUnreadCount(rUc.getUnreadCount() + 1);
               rUc.setLastMessagePreview(preview);
               rUc.setLastMessageSenderUid(senderUid);
               rUc.setLastMessageTime(nowMs);
               rUc.setUpdatedAt(nowMs);
               return new AppendMessageResult(msg, false);
            }
         }

         @Override
         public synchronized List<ChatMessage> listAfterSeq(String conversationId, long afterSeq, int limit) {
            return InMemoryStorageConfig.this.messagesByConv
               .getOrDefault(conversationId, List.of())
               .stream()
               .filter(m -> m.getSeq() > afterSeq)
               .sorted(Comparator.comparingLong(ChatMessage::getSeq))
               .limit((long)limit)
               .toList();
         }

         @Override
         public synchronized List<ChatMessage> listBeforeSeq(String conversationId, Long beforeSeq, int limit) {
            List<ChatMessage> filtered = InMemoryStorageConfig.this.messagesByConv
               .getOrDefault(conversationId, List.of())
               .stream()
               .filter(m -> beforeSeq == null || m.getSeq() < beforeSeq)
               .sorted(Comparator.comparingLong(ChatMessage::getSeq).reversed())
               .limit((long)limit)
               .toList();
            List<ChatMessage> asc = new ArrayList<>(filtered);
            Collections.reverse(asc);
            return asc;
         }
      };
   }

   @Bean
   public RefreshTokenRepository refreshTokenRepository() {
      return new RefreshTokenRepository() {
         @Override
         public void save(RefreshTokenRecord record) {
            InMemoryStorageConfig.this.refreshTokens.put(record.getTokenHash(), record);
         }

         @Override
         public Optional<RefreshTokenRecord> findByTokenHash(String tokenHash) {
            return Optional.ofNullable(InMemoryStorageConfig.this.refreshTokens.get(tokenHash));
         }

         @Override
         public void revoke(String tokenHash) {
            RefreshTokenRecord r = InMemoryStorageConfig.this.refreshTokens.get(tokenHash);
            if (r != null) {
               r.setRevoked(true);
            }
         }

         @Override
         public void revokeAllForUser(String uid) {
            InMemoryStorageConfig.this.refreshTokens.values().stream().filter(r -> uid.equals(r.getUid())).forEach(r -> r.setRevoked(true));
         }
      };
   }

   @Bean
   public SystemConfigRepository systemConfigRepository() {
      return generator -> this.rsaKeyPair.updateAndGet(existing -> existing != null ? existing : (RsaKeyPairRecord)generator.get());
   }

   private static User copyUser(User u) {
      return User.builder()
         .uid(u.getUid())
         .email(u.getEmail())
         .nickName(u.getNickName())
         .privacyLevel(u.getPrivacyLevel())
         .gender(u.getGender())
         .password(u.getPassword())
         .introduction(u.getIntroduction())
         .status(u.getStatus())
         .createTime(u.getCreateTime())
         .lastLoginTime(u.getLastLoginTime())
         .lastLogoutTime(u.getLastLogoutTime())
         .areaName(u.getAreaName())
         .areaCode(u.getAreaCode())
         .build();
   }
}
