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
import com.zzh.youchatbackend.common.storage.GroupJoinRequestRepository;
import com.zzh.youchatbackend.common.storage.GroupMemberRepository;
import com.zzh.youchatbackend.common.storage.GroupRepository;
import com.zzh.youchatbackend.common.storage.MediaRepository;
import com.zzh.youchatbackend.common.storage.MessageRepository;
import com.zzh.youchatbackend.common.storage.RefreshTokenRecord;
import com.zzh.youchatbackend.common.storage.RefreshTokenRepository;
import com.zzh.youchatbackend.common.storage.RsaKeyPairRecord;
import com.zzh.youchatbackend.common.storage.SystemConfigRepository;
import com.zzh.youchatbackend.common.storage.UniqueUidRepository;
import com.zzh.youchatbackend.common.storage.UserRepository;
import com.zzh.youchatbackend.module.chat.entity.enums.ContactApplyStatusEnum;
import com.zzh.youchatbackend.module.chat.entity.enums.GroupMemberRole;
import com.zzh.youchatbackend.module.chat.entity.po.ChatMessage;
import com.zzh.youchatbackend.module.chat.entity.po.Contact;
import com.zzh.youchatbackend.module.chat.entity.po.ContactApply;
import com.zzh.youchatbackend.module.chat.entity.po.Conversation;
import com.zzh.youchatbackend.module.chat.entity.po.GroupJoinRequest;
import com.zzh.youchatbackend.module.chat.entity.po.GroupMember;
import com.zzh.youchatbackend.module.chat.entity.po.UserConversation;
import com.zzh.youchatbackend.module.media.entity.MediaObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;

@Configuration
@ConditionalOnProperty(name = {"youchat.storage.type"}, havingValue = "memory")
public class InMemoryStorageConfig {
   private final ConcurrentHashMap<String, User> users = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<String, UniqueUid> uniqueUids = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<String, Group> groups = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<String, GroupMember> groupMembers = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<String, GroupJoinRequest> groupJoinRequests = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<String, MediaObject> mediaObjects = new ConcurrentHashMap<>();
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
            return uid == null ? Optional.empty() : Optional.ofNullable(InMemoryStorageConfig.this.users.get(uid)).map(InMemoryStorageConfig::copyUser);
         }

         @Override
         public Optional<User> findByEmail(String email) {
            if (email == null) {
               return Optional.empty();
            }
            String lower = email.trim().toLowerCase(Locale.ROOT);
            return InMemoryStorageConfig.this.users.values().stream()
               .filter(u -> u.getEmail() != null && u.getEmail().trim().toLowerCase(Locale.ROOT).equals(lower))
               .findFirst()
               .map(InMemoryStorageConfig::copyUser);
         }

         @Override
         public User save(User user) {
            InMemoryStorageConfig.this.users.put(user.getUid(), copyUser(user));
            return copyUser(user);
         }

         @Override
         public User update(User user) {
            InMemoryStorageConfig.this.users.put(user.getUid(), copyUser(user));
            return copyUser(user);
         }

         @Override
         public List<User> search(String keyword, int limit) {
            if (keyword == null || keyword.isBlank()) {
               return List.of();
            }
            String lower = keyword.trim().toLowerCase(Locale.ROOT);
            return InMemoryStorageConfig.this.users.values().stream()
               .filter(u -> (u.getUid() != null && u.getUid().toLowerCase(Locale.ROOT).contains(lower))
                  || (u.getEmail() != null && u.getEmail().toLowerCase(Locale.ROOT).contains(lower))
                  || (u.getNickName() != null && u.getNickName().toLowerCase(Locale.ROOT).contains(lower)))
               .limit(limit)
               .map(InMemoryStorageConfig::copyUser)
               .toList();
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
            return InMemoryStorageConfig.this.groups.values().stream()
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
   public GroupMemberRepository groupMemberRepository() {
      return new GroupMemberRepository() {
         @Override
         public Optional<GroupMember> find(String gid, String uid) {
            if (gid == null || uid == null) {
               return Optional.empty();
            }
            return Optional.ofNullable(InMemoryStorageConfig.this.groupMembers.get(key(gid, uid)));
         }

         @Override
         public List<GroupMember> listByGid(String gid) {
            return InMemoryStorageConfig.this.groupMembers.values().stream()
               .filter(m -> Objects.equals(gid, m.getGid()))
               .sorted(Comparator.comparingInt((GroupMember m) -> m.getRole() == GroupMemberRole.OWNER ? 0 : (m.getRole() == GroupMemberRole.ADMIN ? 1 : 2))
                  .thenComparingLong(GroupMember::getJoinedAt))
               .toList();
         }

         @Override
         public List<GroupMember> listByUid(String uid) {
            return InMemoryStorageConfig.this.groupMembers.values().stream()
               .filter(m -> Objects.equals(uid, m.getUid()))
               .toList();
         }

         @Override
         public GroupMember upsert(GroupMember member) {
            InMemoryStorageConfig.this.groupMembers.put(key(member.getGid(), member.getUid()), member);
            return member;
         }

         @Override
         public void delete(String gid, String uid) {
            InMemoryStorageConfig.this.groupMembers.remove(key(gid, uid));
         }

         @Override
         public void deleteAllByGid(String gid) {
            InMemoryStorageConfig.this.groupMembers.entrySet().removeIf(e -> Objects.equals(gid, e.getValue().getGid()));
         }
      };
   }

   @Bean
   public GroupJoinRequestRepository groupJoinRequestRepository() {
      return new GroupJoinRequestRepository() {
         @Override
         public GroupJoinRequest save(GroupJoinRequest request) {
            if (request.getRequestId() == null || request.getRequestId().isBlank()) {
               request.setRequestId(UUID.randomUUID().toString());
            }
            InMemoryStorageConfig.this.groupJoinRequests.put(request.getRequestId(), request);
            return request;
         }

         @Override
         public Optional<GroupJoinRequest> findById(String requestId) {
            return requestId == null ? Optional.empty() : Optional.ofNullable(InMemoryStorageConfig.this.groupJoinRequests.get(requestId));
         }

         @Override
         public Optional<GroupJoinRequest> findPending(String gid, String applicantUid) {
            return InMemoryStorageConfig.this.groupJoinRequests.values().stream()
               .filter(r -> Objects.equals(gid, r.getGid()) && Objects.equals(applicantUid, r.getApplicantUid()) && "PENDING".equals(r.getStatus()))
               .findFirst();
         }

         @Override
         public List<GroupJoinRequest> listByGid(String gid) {
            return InMemoryStorageConfig.this.groupJoinRequests.values().stream()
               .filter(r -> Objects.equals(gid, r.getGid()))
               .sorted(Comparator.comparingLong(GroupJoinRequest::getCreatedAt).reversed())
               .toList();
         }

         @Override
         public List<GroupJoinRequest> listPendingByGids(Collection<String> gids) {
            if (gids == null || gids.isEmpty()) {
               return List.of();
            }
            Set<String> set = new HashSet<>(gids);
            return InMemoryStorageConfig.this.groupJoinRequests.values().stream()
               .filter(r -> set.contains(r.getGid()) && "PENDING".equals(r.getStatus()))
               .sorted(Comparator.comparingLong(GroupJoinRequest::getCreatedAt).reversed())
               .toList();
         }

         @Override
         public GroupJoinRequest update(GroupJoinRequest request) {
            return this.save(request);
         }
      };
   }

   @Bean
   public MediaRepository mediaRepository() {
      return new MediaRepository() {
         @Override
         public MediaObject save(MediaObject media) {
            InMemoryStorageConfig.this.mediaObjects.put(media.getMediaId(), media);
            return media;
         }

         @Override
         public Optional<MediaObject> findById(String mediaId) {
            return mediaId == null ? Optional.empty() : Optional.ofNullable(InMemoryStorageConfig.this.mediaObjects.get(mediaId));
         }

         @Override
         public MediaObject update(MediaObject media) {
            InMemoryStorageConfig.this.mediaObjects.put(media.getMediaId(), media);
            return media;
         }

         @Override
         public void delete(String mediaId) {
            InMemoryStorageConfig.this.mediaObjects.remove(mediaId);
         }
      };
   }

   @Bean
   public ContactRepository contactRepository() {
      return new ContactRepository() {
         @Override
         public Optional<Contact> find(String uid, String contactId) {
            return Optional.ofNullable(InMemoryStorageConfig.this.contacts.get(key(uid, contactId)));
         }

         @Override
         public List<Contact> listByUid(String uid) {
            return InMemoryStorageConfig.this.contacts.values().stream().filter(c -> uid.equals(c.getUid())).toList();
         }

         @Override
         public Contact upsert(Contact contact) {
            InMemoryStorageConfig.this.contacts.put(key(contact.getUid(), contact.getContactId()), contact);
            return contact;
         }

         @Override
         public void delete(String uid, String contactId) {
            InMemoryStorageConfig.this.contacts.remove(key(uid, contactId));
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
            return InMemoryStorageConfig.this.applies.values().stream()
               .filter(a -> applicantId.equals(a.getApplicantId()) && contactId.equals(a.getContactId()))
               .filter(a -> a.getStatus() == ContactApplyStatusEnum.NOT_OPERATED)
               .findFirst();
         }

         @Override
         public List<ContactApply> listIncoming(String contactId) {
            return InMemoryStorageConfig.this.applies.values().stream()
               .filter(a -> contactId.equals(a.getContactId()))
               .sorted(Comparator.comparing(ContactApply::getApplyTime, Comparator.nullsLast(Comparator.reverseOrder())))
               .toList();
         }

         @Override
         public List<ContactApply> listOutgoing(String applicantId) {
            return InMemoryStorageConfig.this.applies.values().stream()
               .filter(a -> applicantId.equals(a.getApplicantId()))
               .sorted(Comparator.comparing(ContactApply::getApplyTime, Comparator.nullsLast(Comparator.reverseOrder())))
               .toList();
         }

         @Override
         public ContactApply updateStatus(long applyId, ContactApplyStatusEnum status, String operatorId) {
            ContactApply apply = InMemoryStorageConfig.this.applies.get(applyId);
            if (apply == null) {
               throw new BusinessException(HttpStatus.NOT_FOUND, "Friend request not found");
            }
            apply.setStatus(status);
            apply.setOperatorId(operatorId);
            return apply;
         }
      };
   }

   @Bean
   public ConversationRepository conversationRepository() {
      return new ConversationRepository() {
         @Override
         public Optional<Conversation> findById(String conversationId) {
            return conversationId == null ? Optional.empty() : Optional.ofNullable(InMemoryStorageConfig.this.conversations.get(conversationId));
         }

         @Override
         public synchronized Conversation getOrCreateDirect(String uidA, String uidB) {
            String cid = Conversation.directConversationId(uidA, uidB);
            long now = System.currentTimeMillis();
            Conversation conv = InMemoryStorageConfig.this.conversations.computeIfAbsent(cid, id -> {
               List<String> parts = new ArrayList<>(Arrays.asList(uidA, uidB));
               Collections.sort(parts);
               return Conversation.builder()
                  .conversationId(id)
                  .type("DIRECT")
                  .participantIds(parts)
                  .lastSeq(0L)
                  .lastMessagePreview("")
                  .lastMessageTime(0L)
                  .dissolved(false)
                  .createdAt(now)
                  .updatedAt(now)
                  .build();
            });
            UserConversation ucA = InMemoryStorageConfig.this.userConversations.computeIfAbsent(
               key(uidA, cid),
               k -> UserConversation.builder()
                  .uid(uidA).conversationId(cid).peerUid(uidB).type("DIRECT")
                  .unreadCount(0).lastReadSeq(0L).lastSeq(conv.getLastSeq())
                  .lastMessagePreview(conv.getLastMessagePreview()).lastMessageSenderUid(conv.getLastMessageSenderUid())
                  .lastMessageTime(conv.getLastMessageTime()).updatedAt(now).build()
            );
            ucA.setHidden(false);
            InMemoryStorageConfig.this.userConversations.computeIfAbsent(
               key(uidB, cid),
               k -> UserConversation.builder()
                  .uid(uidB).conversationId(cid).peerUid(uidA).type("DIRECT")
                  .unreadCount(0).lastReadSeq(0L).lastSeq(conv.getLastSeq())
                  .lastMessagePreview(conv.getLastMessagePreview()).lastMessageSenderUid(conv.getLastMessageSenderUid())
                  .lastMessageTime(conv.getLastMessageTime()).updatedAt(now).build()
            );
            return conv;
         }

         @Override
         public synchronized Conversation createGroupConversation(String gid, List<String> memberUids, long nowMs) {
            String cid = Conversation.groupConversationId(gid);
            List<String> parts = new ArrayList<>(new LinkedHashSet<>(memberUids == null ? List.of() : memberUids));
            Collections.sort(parts);
            Conversation conv = Conversation.builder()
               .conversationId(cid).type("GROUP").groupId(gid).participantIds(parts)
               .lastSeq(0L).lastMessagePreview("").lastMessageTime(nowMs).dissolved(false)
               .createdAt(nowMs).updatedAt(nowMs).build();
            InMemoryStorageConfig.this.conversations.put(cid, conv);
            for (String uid : parts) {
               InMemoryStorageConfig.this.userConversations.put(
                  key(uid, cid),
                  UserConversation.builder()
                     .uid(uid).conversationId(cid).groupId(gid).type("GROUP")
                     .unreadCount(0).lastReadSeq(0L).lastSeq(0L)
                     .lastMessagePreview("").lastMessageTime(nowMs).updatedAt(nowMs).build()
               );
            }
            return conv;
         }

         @Override
         public synchronized void addGroupParticipant(String gid, String uid, long nowMs) {
            String cid = Conversation.groupConversationId(gid);
            Conversation conv = InMemoryStorageConfig.this.conversations.computeIfAbsent(
               cid,
               id -> Conversation.builder().conversationId(id).type("GROUP").groupId(gid).participantIds(new ArrayList<>()).createdAt(nowMs).updatedAt(nowMs).build()
            );
            Set<String> parts = new LinkedHashSet<>(conv.getParticipantIds() == null ? List.of() : conv.getParticipantIds());
            parts.add(uid);
            conv.setParticipantIds(new ArrayList<>(parts));
            conv.setUpdatedAt(nowMs);
            UserConversation uc = InMemoryStorageConfig.this.userConversations.computeIfAbsent(
               key(uid, cid),
               k -> UserConversation.builder().uid(uid).conversationId(cid).groupId(gid).type("GROUP").build()
            );
            uc.setHidden(false);
            uc.setUnreadCount(0);
            uc.setLastReadSeq(conv.getLastSeq());
            uc.setLastSeq(conv.getLastSeq());
            uc.setLastMessagePreview(conv.getLastMessagePreview());
            uc.setLastMessageSenderUid(conv.getLastMessageSenderUid());
            uc.setLastMessageTime(Math.max(conv.getLastMessageTime(), nowMs));
            uc.setUpdatedAt(nowMs);
         }

         @Override
         public synchronized void removeGroupParticipant(String gid, String uid) {
            String cid = Conversation.groupConversationId(gid);
            Conversation conv = InMemoryStorageConfig.this.conversations.get(cid);
            if (conv != null && conv.getParticipantIds() != null) {
               List<String> next = new ArrayList<>(conv.getParticipantIds());
               next.remove(uid);
               conv.setParticipantIds(next);
               conv.setUpdatedAt(System.currentTimeMillis());
            }
            InMemoryStorageConfig.this.userConversations.remove(key(uid, cid));
         }

         @Override
         public synchronized void markConversationDissolved(String conversationId, long nowMs) {
            Conversation conv = InMemoryStorageConfig.this.conversations.get(conversationId);
            if (conv != null) {
               conv.setDissolved(true);
               conv.setUpdatedAt(nowMs);
            }
         }

         @Override
         public Optional<UserConversation> findUserConversation(String uid, String conversationId) {
            return Optional.ofNullable(InMemoryStorageConfig.this.userConversations.get(key(uid, conversationId)));
         }

         @Override
         public List<UserConversation> listByConversation(String conversationId) {
            return InMemoryStorageConfig.this.userConversations.values().stream()
               .filter(uc -> Objects.equals(conversationId, uc.getConversationId()))
               .toList();
         }

         @Override
         public List<UserConversation> listByUser(String uid) {
            return InMemoryStorageConfig.this.userConversations.values().stream()
               .filter(uc -> uid.equals(uc.getUid()) && !uc.isHidden())
               .sorted(
                  Comparator.comparing(UserConversation::isPinned).reversed()
                     .thenComparing(Comparator.comparingLong(UserConversation::getPinnedAt).reversed())
                     .thenComparing(Comparator.comparingLong(UserConversation::getLastMessageTime).reversed())
                     .thenComparing(Comparator.comparingLong(UserConversation::getUpdatedAt).reversed())
               )
               .toList();
         }

         @Override
         public synchronized UserConversation markRead(String uid, String conversationId, long readSeq) {
            UserConversation uc = InMemoryStorageConfig.this.userConversations.get(key(uid, conversationId));
            if (uc == null) {
               throw new BusinessException(HttpStatus.NOT_FOUND, "Conversation not found");
            }
            long effective = Math.min(Math.max(uc.getLastReadSeq(), readSeq), uc.getLastSeq());
            uc.setLastReadSeq(effective);
            int unread = effective >= uc.getLastSeq() ? 0 : (int)Math.min(uc.getUnreadCount(), uc.getLastSeq() - effective);
            uc.setUnreadCount(unread);
            if (unread == 0 || effective >= uc.getLastSeq()) {
               uc.setMentionCount(0);
            }
            uc.setUpdatedAt(System.currentTimeMillis());
            return uc;
         }

         @Override
         public synchronized UserConversation setPinned(String uid, String conversationId, boolean pinned, long nowMs) {
            UserConversation uc = InMemoryStorageConfig.this.userConversations.get(key(uid, conversationId));
            if (uc == null) {
               throw new BusinessException(HttpStatus.NOT_FOUND, "Conversation not found");
            }
            uc.setPinned(pinned);
            uc.setPinnedAt(pinned ? nowMs : 0L);
            uc.setUpdatedAt(nowMs);
            return uc;
         }

         @Override
         public synchronized UserConversation clearHistory(String uid, String conversationId, long nowMs) {
            UserConversation uc = InMemoryStorageConfig.this.userConversations.get(key(uid, conversationId));
            if (uc == null) {
               throw new BusinessException(HttpStatus.NOT_FOUND, "Conversation not found");
            }
            uc.setClearedBeforeSeq(uc.getLastSeq());
            uc.setLastReadSeq(uc.getLastSeq());
            uc.setUnreadCount(0);
            uc.setMentionCount(0);
            uc.setLastMessagePreview("");
            uc.setUpdatedAt(nowMs);
            return uc;
         }

         @Override
         public synchronized void hideConversation(String uid, String conversationId, boolean clearHistory, long nowMs) {
            UserConversation uc = InMemoryStorageConfig.this.userConversations.get(key(uid, conversationId));
            if (uc != null) {
               uc.setHidden(true);
               uc.setPinned(false);
               uc.setPinnedAt(0L);
               uc.setUnreadCount(0);
               uc.setMentionCount(0);
               uc.setLastReadSeq(uc.getLastSeq());
               if (clearHistory) {
                  uc.setClearedBeforeSeq(uc.getLastSeq());
                  uc.setLastMessagePreview("");
               }
               uc.setUpdatedAt(nowMs);
            }
         }

         @Override
         public synchronized void unhideConversation(String uid, String conversationId, long nowMs) {
            UserConversation uc = InMemoryStorageConfig.this.userConversations.get(key(uid, conversationId));
            if (uc != null && uc.isHidden()) {
               uc.setHidden(false);
               uc.setUpdatedAt(nowMs);
            }
         }
      };
   }

   @Bean
   public MessageRepository messageRepository() {
      return new MessageRepository() {
         @Override
         public synchronized AppendMessageResult appendMessageAtomic(
            ChatMessage draft, List<String> participantUids, String preview, List<String> mentionedUids, long nowMs
         ) {
            String cid = draft.getConversationId();
            String senderUid = draft.getSenderUid();
            String clientMsgId = draft.getClientMsgId();
            String dedupKey = cid + "::" + senderUid + "::" + clientMsgId;
            ChatMessage existing = InMemoryStorageConfig.this.dedupMessages.get(dedupKey);
            if (existing != null) {
               return new AppendMessageResult(existing, true);
            }
            Set<String> partsSet = new LinkedHashSet<>(participantUids == null ? List.of() : participantUids);
            if (senderUid != null && !senderUid.isBlank()) {
               partsSet.add(senderUid);
            }
            List<String> allParticipants = new ArrayList<>(partsSet);
            boolean isGroup = cid.startsWith("group_");
            Conversation conv = InMemoryStorageConfig.this.conversations.computeIfAbsent(cid, id -> {
               List<String> sorted = new ArrayList<>(allParticipants);
               Collections.sort(sorted);
               return Conversation.builder()
                  .conversationId(id).type(isGroup ? "GROUP" : "DIRECT")
                  .groupId(isGroup ? cid.substring(6) : null)
                  .participantIds(sorted).lastSeq(0L).createdAt(nowMs).updatedAt(nowMs).build();
            });
            long nextSeq = conv.getLastSeq() + 1L;
            String safePreview = preview == null ? "" : (preview.length() <= 80 ? preview : preview.substring(0, 80));
            String msgId = (draft.getMsgId() != null && !draft.getMsgId().isBlank()) ? draft.getMsgId() : UUID.randomUUID().toString();
            ChatMessage msg = ChatMessage.builder()
               .msgId(msgId)
               .conversationId(cid)
               .seq(nextSeq)
               .clientMsgId(clientMsgId)
               .senderUid(senderUid)
               .receiverUid(draft.getReceiverUid())
               .msgType(draft.getMsgType())
               .content(draft.getContent() == null ? "" : draft.getContent())
               .createdAt(nowMs)
               .mediaId(draft.getMediaId())
               .mediaUrl(draft.getMediaUrl())
               .thumbnailUrl(draft.getThumbnailUrl())
               .fileName(draft.getFileName())
               .mimeType(draft.getMimeType())
               .fileSize(draft.getFileSize())
               .mediaWidth(draft.getMediaWidth())
               .mediaHeight(draft.getMediaHeight())
               .mediaDurationMs(draft.getMediaDurationMs())
               .replyToMsgId(draft.getReplyToMsgId())
               .replyToSeq(draft.getReplyToSeq())
               .replyToSenderUid(draft.getReplyToSenderUid())
               .replyToSenderName(draft.getReplyToSenderName())
               .replyToPreview(draft.getReplyToPreview())
               .mentionedUids(mentionedUids == null || mentionedUids.isEmpty() ? null : new ArrayList<>(mentionedUids))
               .recalled(false)
               .forwardTitle(draft.getForwardTitle())
               .forwardItemsJson(draft.getForwardItemsJson())
               .build();
            InMemoryStorageConfig.this.messagesByConv.computeIfAbsent(cid, k -> new ArrayList<>()).add(msg);
            InMemoryStorageConfig.this.dedupMessages.put(dedupKey, msg);
            conv.setLastSeq(nextSeq);
            conv.setLastMessagePreview(safePreview);
            conv.setLastMessageSenderUid(senderUid);
            conv.setLastMessageTime(nowMs);
            conv.setUpdatedAt(nowMs);

            Set<String> mentionSet = new HashSet<>(mentionedUids == null ? List.of() : mentionedUids);
            boolean mentionAll = mentionSet.contains("ALL");
            boolean isSystem = "SYSTEM".equalsIgnoreCase(draft.getMsgType());
            for (String uid : allParticipants) {
               String peerUid = isGroup ? null : (uid.equals(senderUid) ? draft.getReceiverUid() : senderUid);
               UserConversation uc = InMemoryStorageConfig.this.userConversations.computeIfAbsent(
                  key(uid, cid),
                  k -> UserConversation.builder()
                     .uid(uid).conversationId(cid).peerUid(peerUid).groupId(conv.getGroupId()).type(conv.getType()).build()
               );
               uc.setLastSeq(nextSeq);
               uc.setLastMessagePreview(safePreview);
               uc.setLastMessageSenderUid(senderUid);
               uc.setLastMessageTime(nowMs);
               uc.setHidden(false);
               uc.setUpdatedAt(nowMs);
               if (uid.equals(senderUid)) {
                  uc.setLastReadSeq(nextSeq);
                  uc.setUnreadCount(0);
                  uc.setMentionCount(0);
               } else if (!isSystem) {
                  uc.setUnreadCount(uc.getUnreadCount() + 1);
                  if (mentionAll || mentionSet.contains(uid)) {
                     uc.setMentionCount(uc.getMentionCount() + 1);
                  }
               }
            }
            return new AppendMessageResult(msg, false);
         }

         @Override
         public synchronized Optional<ChatMessage> findByMsgId(String conversationId, String msgId) {
            return InMemoryStorageConfig.this.messagesByConv.getOrDefault(conversationId, List.of()).stream()
               .filter(m -> Objects.equals(msgId, m.getMsgId()))
               .findFirst();
         }

         @Override
         public synchronized List<ChatMessage> findByMsgIds(String conversationId, List<String> msgIds) {
            if (msgIds == null || msgIds.isEmpty()) {
               return List.of();
            }
            Set<String> idSet = new HashSet<>(msgIds);
            return InMemoryStorageConfig.this.messagesByConv.getOrDefault(conversationId, List.of()).stream()
               .filter(m -> idSet.contains(m.getMsgId()))
               .sorted(Comparator.comparingLong(ChatMessage::getSeq))
               .toList();
         }

         @Override
         public synchronized ChatMessage markRecalled(String conversationId, String msgId, String recalledByUid, String recalledPreview, long recalledAt) {
            ChatMessage m = this.findByMsgId(conversationId, msgId)
               .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Message not found"));
            m.setRecalled(true);
            m.setRecalledAt(recalledAt);
            m.setRecalledByUid(recalledByUid);
            m.setContent(recalledPreview);
            m.setMediaUrl(null);
            m.setThumbnailUrl(null);
            m.setForwardItemsJson(null);
            Conversation conv = InMemoryStorageConfig.this.conversations.get(conversationId);
            if (conv != null && conv.getLastSeq() == m.getSeq()) {
               conv.setLastMessagePreview(recalledPreview);
               conv.setUpdatedAt(recalledAt);
            }
            InMemoryStorageConfig.this.userConversations.values().stream()
               .filter(uc -> conversationId.equals(uc.getConversationId()) && uc.getLastSeq() == m.getSeq())
               .forEach(uc -> {
                  uc.setLastMessagePreview(recalledPreview);
                  uc.setUpdatedAt(recalledAt);
               });
            return m;
         }

         @Override
         public synchronized List<ChatMessage> listAfterSeq(String conversationId, long afterSeq, long minExclusiveSeq, int limit) {
            long effectiveAfter = Math.max(afterSeq, minExclusiveSeq);
            return InMemoryStorageConfig.this.messagesByConv.getOrDefault(conversationId, List.of()).stream()
               .filter(m -> m.getSeq() > effectiveAfter)
               .sorted(Comparator.comparingLong(ChatMessage::getSeq))
               .limit(limit)
               .toList();
         }

         @Override
         public synchronized List<ChatMessage> listBeforeSeq(String conversationId, Long beforeSeq, long minExclusiveSeq, int limit) {
            List<ChatMessage> filtered = InMemoryStorageConfig.this.messagesByConv.getOrDefault(conversationId, List.of()).stream()
               .filter(m -> m.getSeq() > minExclusiveSeq)
               .filter(m -> beforeSeq == null || m.getSeq() < beforeSeq)
               .sorted(Comparator.comparingLong(ChatMessage::getSeq).reversed())
               .limit(limit)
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
         public void markRotated(String tokenHash, long rotatedAt) {
            RefreshTokenRecord r = InMemoryStorageConfig.this.refreshTokens.get(tokenHash);
            if (r != null) {
               r.setRevoked(true);
               r.setRotatedAt(rotatedAt);
            }
         }

         @Override
         public void revoke(String tokenHash) {
            RefreshTokenRecord r = InMemoryStorageConfig.this.refreshTokens.get(tokenHash);
            if (r != null) {
               r.setRevoked(true);
               r.setRotatedAt(0L);
            }
         }

         @Override
         public void revokeAllForUser(String uid) {
            this.revokeAllForUserExcept(uid, null);
         }

         @Override
         public void revokeAllForUserExcept(String uid, String excludeTokenHash) {
            boolean hasExclude = excludeTokenHash != null && !excludeTokenHash.isBlank();
            InMemoryStorageConfig.this.refreshTokens.values().stream()
               .filter(r -> uid.equals(r.getUid()))
               .filter(r -> !hasExclude || !excludeTokenHash.equals(r.getTokenHash()))
               .forEach(r -> {
                  r.setRevoked(true);
                  r.setRotatedAt(0L);
               });
         }
      };
   }

   @Bean
   public SystemConfigRepository systemConfigRepository() {
      return generator -> this.rsaKeyPair.updateAndGet(existing -> existing != null ? existing : generator.get());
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
         .avatarUrl(u.getAvatarUrl())
         .avatarMediaId(u.getAvatarMediaId())
         .build();
   }
}
