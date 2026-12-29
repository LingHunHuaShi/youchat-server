package com.zzh.youchatbackend.common.storage.mysql;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.zzh.youchatbackend.common.entity.enums.UniqueUidStatusEnum;
import com.zzh.youchatbackend.common.entity.po.Group;
import com.zzh.youchatbackend.common.entity.po.UniqueUid;
import com.zzh.youchatbackend.common.entity.po.User;
import com.zzh.youchatbackend.common.entity.query.GroupQuery;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.mapper.GroupMapper;
import com.zzh.youchatbackend.common.mapper.UniqueUidMapper;
import com.zzh.youchatbackend.common.mapper.UserMapper;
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
import com.zzh.youchatbackend.module.chat.mapper.ContactApplyMapper;
import com.zzh.youchatbackend.module.chat.mapper.ContactMapper;
import com.zzh.youchatbackend.module.media.entity.MediaObject;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
@ConditionalOnProperty(name = {"youchat.storage.type"}, havingValue = "mysql")
public class MySqlStorageConfig {
   @Bean
   public UserRepository userRepository(UserMapper userMapper) {
      return new UserRepository() {
         @Override
         public Optional<User> findByUid(String uid) {
            return Optional.ofNullable(userMapper.selectById(uid));
         }

         @Override
         public Optional<User> findByEmail(String email) {
            if (email == null) {
               return Optional.empty();
            }
            LambdaQueryWrapper<User> qw = new LambdaQueryWrapper<>();
            qw.eq(User::getEmail, email.trim().toLowerCase(Locale.ROOT));
            return Optional.ofNullable(userMapper.selectOne(qw));
         }

         @Override
         public User save(User user) {
            userMapper.insert(user);
            return user;
         }

         @Override
         public User update(User user) {
            userMapper.updateById(user);
            return user;
         }

         @Override
         public List<User> search(String keyword, int limit) {
            if (keyword == null || keyword.isBlank()) {
               return List.of();
            }
            String kw = keyword.trim();
            LambdaQueryWrapper<User> qw = new LambdaQueryWrapper<>();
            qw.eq(User::getUid, kw).or().like(User::getNickName, kw).or().like(User::getEmail, kw);
            qw.last("LIMIT " + Math.max(1, limit));
            return userMapper.selectList(qw);
         }

         @Override
         public List<User> findAll() {
            return userMapper.selectList(null);
         }
      };
   }

   @Bean
   public UniqueUidRepository uniqueUidRepository(UniqueUidMapper mapper) {
      return new UniqueUidRepository() {
         @Override
         public Optional<UniqueUid> findByEmail(String email) {
            LambdaQueryWrapper<UniqueUid> qw = new LambdaQueryWrapper<>();
            qw.eq(UniqueUid::getEmail, email.trim().toLowerCase(Locale.ROOT));
            return Optional.ofNullable(mapper.selectOne(qw));
         }

         @Override
         public void markInUse(String email) {
            LambdaUpdateWrapper<UniqueUid> uw = new LambdaUpdateWrapper<>();
            uw.eq(UniqueUid::getEmail, email.trim().toLowerCase(Locale.ROOT)).set(UniqueUid::getStatus, UniqueUidStatusEnum.IN_USE);
            mapper.update(null, uw);
         }
      };
   }

   @Bean
   public GroupRepository groupRepository(GroupMapper mapper) {
      return new GroupRepository() {
         @Override
         public Optional<Group> findByGid(String gid) {
            return Optional.ofNullable(mapper.selectById(gid));
         }

         @Override
         public List<Group> findByOwnerUid(String ownerUid) {
            return mapper.selectList(new LambdaQueryWrapper<Group>().eq(Group::getOwnerUid, ownerUid));
         }

         @Override
         public List<Group> findList(GroupQuery query) {
            LambdaQueryWrapper<Group> qw = new LambdaQueryWrapper<>();
            if (query != null) {
               if (query.getGid() != null) {
                  qw.eq(Group::getGid, query.getGid());
               }
               if (query.getOwnerUid() != null) {
                  qw.eq(Group::getOwnerUid, query.getOwnerUid());
               }
               if (query.getGroupName() != null) {
                  qw.eq(Group::getGroupName, query.getGroupName());
               }
            }
            return mapper.selectList(qw);
         }

         @Override
         public Group save(Group group) {
            mapper.insert(group);
            return group;
         }

         @Override
         public Group update(Group group) {
            mapper.updateById(group);
            return group;
         }

         @Override
         public void deleteByGid(String gid) {
            mapper.deleteById(gid);
         }
      };
   }

   @Bean
   public GroupMemberRepository groupMemberRepository(JdbcTemplate jdbc) {
      jdbc.execute(
         "CREATE TABLE IF NOT EXISTS `group_member` (`gid` VARCHAR(32) NOT NULL, `uid` VARCHAR(32) NOT NULL, `role` VARCHAR(16) NOT NULL DEFAULT 'MEMBER', `nickname_in_group` VARCHAR(64) NULL, `invited_by_uid` VARCHAR(32) NULL, `joined_at` BIGINT NOT NULL, `updated_at` BIGINT NOT NULL, PRIMARY KEY (`gid`, `uid`), KEY `idx_group_member_uid` (`uid`)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci"
      );
      return new GroupMemberRepository() {
         @Override
         public Optional<GroupMember> find(String gid, String uid) {
            return jdbc.query("SELECT * FROM group_member WHERE gid = ? AND uid = ?", MySqlStorageConfig::mapGroupMember, gid, uid).stream().findFirst();
         }

         @Override
         public List<GroupMember> listByGid(String gid) {
            return jdbc.query(
               "SELECT * FROM group_member WHERE gid = ? ORDER BY FIELD(role, 'OWNER', 'ADMIN', 'MEMBER'), joined_at ASC",
               MySqlStorageConfig::mapGroupMember,
               gid
            );
         }

         @Override
         public List<GroupMember> listByUid(String uid) {
            return jdbc.query("SELECT * FROM group_member WHERE uid = ?", MySqlStorageConfig::mapGroupMember, uid);
         }

         @Override
         public GroupMember upsert(GroupMember m) {
            jdbc.update(
               "INSERT INTO group_member (gid, uid, role, nickname_in_group, invited_by_uid, joined_at, updated_at) VALUES (?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE role=VALUES(role), nickname_in_group=VALUES(nickname_in_group), invited_by_uid=VALUES(invited_by_uid), updated_at=VALUES(updated_at)",
               m.getGid(), m.getUid(), (m.getRole() == null ? GroupMemberRole.MEMBER : m.getRole()).name(),
               m.getNicknameInGroup(), m.getInvitedByUid(), m.getJoinedAt(), m.getUpdatedAt()
            );
            return m;
         }

         @Override
         public void delete(String gid, String uid) {
            jdbc.update("DELETE FROM group_member WHERE gid = ? AND uid = ?", gid, uid);
         }

         @Override
         public void deleteAllByGid(String gid) {
            jdbc.update("DELETE FROM group_member WHERE gid = ?", gid);
         }
      };
   }

   @Bean
   public GroupJoinRequestRepository groupJoinRequestRepository(JdbcTemplate jdbc) {
      jdbc.execute(
         "CREATE TABLE IF NOT EXISTS `group_join_request` (`request_id` VARCHAR(64) NOT NULL, `gid` VARCHAR(32) NOT NULL, `applicant_uid` VARCHAR(32) NOT NULL, `inviter_uid` VARCHAR(32) NULL, `request_type` VARCHAR(16) NOT NULL, `reason` VARCHAR(512) NULL, `status` VARCHAR(16) NOT NULL DEFAULT 'PENDING', `operator_uid` VARCHAR(32) NULL, `created_at` BIGINT NOT NULL, `handled_at` BIGINT NOT NULL DEFAULT 0, PRIMARY KEY (`request_id`), KEY `idx_group_req_gid` (`gid`), KEY `idx_group_req_status` (`status`)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci"
      );
      return new GroupJoinRequestRepository() {
         @Override
         public GroupJoinRequest save(GroupJoinRequest r) {
            if (r.getRequestId() == null || r.getRequestId().isBlank()) {
               r.setRequestId(UUID.randomUUID().toString());
            }
            jdbc.update(
               "INSERT INTO group_join_request (request_id, gid, applicant_uid, inviter_uid, request_type, reason, status, operator_uid, created_at, handled_at) VALUES (?,?,?,?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE status=VALUES(status), operator_uid=VALUES(operator_uid), handled_at=VALUES(handled_at), reason=VALUES(reason)",
               r.getRequestId(), r.getGid(), r.getApplicantUid(), r.getInviterUid(), r.getRequestType(), r.getReason(), r.getStatus(), r.getOperatorUid(), r.getCreatedAt(), r.getHandledAt()
            );
            return r;
         }

         @Override
         public Optional<GroupJoinRequest> findById(String requestId) {
            return jdbc.query("SELECT * FROM group_join_request WHERE request_id = ?", MySqlStorageConfig::mapGroupJoinRequest, requestId).stream().findFirst();
         }

         @Override
         public Optional<GroupJoinRequest> findPending(String gid, String applicantUid) {
            return jdbc.query(
               "SELECT * FROM group_join_request WHERE gid = ? AND applicant_uid = ? AND status = 'PENDING' LIMIT 1",
               MySqlStorageConfig::mapGroupJoinRequest,
               gid, applicantUid
            ).stream().findFirst();
         }

         @Override
         public List<GroupJoinRequest> listByGid(String gid) {
            return jdbc.query("SELECT * FROM group_join_request WHERE gid = ? ORDER BY created_at DESC", MySqlStorageConfig::mapGroupJoinRequest, gid);
         }

         @Override
         public List<GroupJoinRequest> listPendingByGids(Collection<String> gids) {
            if (gids == null || gids.isEmpty()) {
               return List.of();
            }
            String placeholders = gids.stream().map(g -> "?").collect(Collectors.joining(","));
            return jdbc.query(
               "SELECT * FROM group_join_request WHERE status = 'PENDING' AND gid IN (" + placeholders + ") ORDER BY created_at DESC",
               MySqlStorageConfig::mapGroupJoinRequest,
               gids.toArray()
            );
         }

         @Override
         public GroupJoinRequest update(GroupJoinRequest request) {
            return this.save(request);
         }
      };
   }

   @Bean
   public MediaRepository mediaRepository(JdbcTemplate jdbc) {
      jdbc.execute(
         "CREATE TABLE IF NOT EXISTS `media_object` (`media_id` VARCHAR(64) NOT NULL, `owner_uid` VARCHAR(32) NOT NULL, `kind` VARCHAR(24) NOT NULL, `file_name` VARCHAR(255) NULL, `mime_type` VARCHAR(128) NULL, `size_bytes` BIGINT NOT NULL DEFAULT 0, `storage_backend` VARCHAR(16) NOT NULL, `object_key` VARCHAR(512) NULL, `thumbnail_key` VARCHAR(512) NULL, `width` INT NULL, `height` INT NULL, `duration_ms` BIGINT NULL, `sha256` VARCHAR(128) NULL, `status` VARCHAR(16) NOT NULL DEFAULT 'PENDING', `chunk_count` INT NOT NULL DEFAULT 0, `thumb_chunk_count` INT NOT NULL DEFAULT 0, `created_at` BIGINT NOT NULL, `completed_at` BIGINT NULL, PRIMARY KEY (`media_id`), KEY `idx_media_owner` (`owner_uid`)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci"
      );
      return new MediaRepository() {
         @Override
         public MediaObject save(MediaObject m) {
            jdbc.update(
               "INSERT INTO media_object (media_id, owner_uid, kind, file_name, mime_type, size_bytes, storage_backend, object_key, thumbnail_key, width, height, duration_ms, sha256, status, chunk_count, thumb_chunk_count, created_at, completed_at) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE size_bytes=VALUES(size_bytes), object_key=VALUES(object_key), thumbnail_key=VALUES(thumbnail_key), width=VALUES(width), height=VALUES(height), duration_ms=VALUES(duration_ms), sha256=VALUES(sha256), status=VALUES(status), chunk_count=VALUES(chunk_count), thumb_chunk_count=VALUES(thumb_chunk_count), completed_at=VALUES(completed_at)",
               m.getMediaId(), m.getOwnerUid(), m.getKind(), m.getFileName(), m.getMimeType(), m.getSizeBytes(),
               m.getStorageBackend(), m.getObjectKey(), m.getThumbnailKey(), m.getWidth(), m.getHeight(),
               m.getDurationMs(), m.getSha256(), m.getStatus(), m.getChunkCount(), m.getThumbChunkCount(),
               m.getCreatedAt(), m.getCompletedAt()
            );
            return m;
         }

         @Override
         public Optional<MediaObject> findById(String mediaId) {
            return jdbc.query("SELECT * FROM media_object WHERE media_id = ?", MySqlStorageConfig::mapMediaObject, mediaId).stream().findFirst();
         }

         @Override
         public MediaObject update(MediaObject media) {
            return this.save(media);
         }

         @Override
         public void delete(String mediaId) {
            jdbc.update("DELETE FROM media_object WHERE media_id = ?", mediaId);
         }
      };
   }

   @Bean
   public ContactRepository contactRepository(ContactMapper mapper) {
      return new ContactRepository() {
         @Override
         public Optional<Contact> find(String uid, String contactId) {
            return Optional.ofNullable(mapper.selectOne(new LambdaQueryWrapper<Contact>().eq(Contact::getUid, uid).eq(Contact::getContactId, contactId)));
         }

         @Override
         public List<Contact> listByUid(String uid) {
            return mapper.selectList(new LambdaQueryWrapper<Contact>().eq(Contact::getUid, uid));
         }

         @Override
         public Contact upsert(Contact contact) {
            if (this.find(contact.getUid(), contact.getContactId()).isPresent()) {
               mapper.update(contact, new LambdaQueryWrapper<Contact>().eq(Contact::getUid, contact.getUid()).eq(Contact::getContactId, contact.getContactId()));
            } else {
               mapper.insert(contact);
            }
            return contact;
         }

         @Override
         public void delete(String uid, String contactId) {
            mapper.delete(new LambdaQueryWrapper<Contact>().eq(Contact::getUid, uid).eq(Contact::getContactId, contactId));
         }
      };
   }

   @Bean
   public ContactApplyRepository contactApplyRepository(ContactApplyMapper mapper) {
      return new ContactApplyRepository() {
         @Override
         public ContactApply save(ContactApply apply) {
            mapper.insert(apply);
            return apply;
         }

         @Override
         public Optional<ContactApply> findById(long applyId) {
            return Optional.ofNullable(mapper.selectById(applyId));
         }

         @Override
         public Optional<ContactApply> findPending(String applicantId, String contactId) {
            return Optional.ofNullable(mapper.selectOne(
               new LambdaQueryWrapper<ContactApply>()
                  .eq(ContactApply::getApplicantId, applicantId)
                  .eq(ContactApply::getContactId, contactId)
                  .eq(ContactApply::getStatus, ContactApplyStatusEnum.NOT_OPERATED)
            ));
         }

         @Override
         public List<ContactApply> listIncoming(String contactId) {
            return mapper.selectList(new LambdaQueryWrapper<ContactApply>().eq(ContactApply::getContactId, contactId).orderByDesc(ContactApply::getApplyTime));
         }

         @Override
         public List<ContactApply> listOutgoing(String applicantId) {
            return mapper.selectList(new LambdaQueryWrapper<ContactApply>().eq(ContactApply::getApplicantId, applicantId).orderByDesc(ContactApply::getApplyTime));
         }

         @Override
         public ContactApply updateStatus(long applyId, ContactApplyStatusEnum status, String operatorId) {
            mapper.update(null, new LambdaUpdateWrapper<ContactApply>().eq(ContactApply::getApplyId, applyId).set(ContactApply::getStatus, status).set(ContactApply::getOperatorId, operatorId));
            return this.findById(applyId).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Friend request not found"));
         }
      };
   }

   @Bean
   public ConversationRepository conversationRepository(JdbcTemplate jdbc, TransactionTemplate txTemplate) {
      return new ConversationRepository() {
         @Override
         public Optional<Conversation> findById(String cid) {
            return jdbc.query("SELECT * FROM conversation WHERE conversation_id = ?", MySqlStorageConfig::mapConversation, cid).stream().findFirst();
         }

         @Override
         public Conversation getOrCreateDirect(String uidA, String uidB) {
            String cid = Conversation.directConversationId(uidA, uidB);
            return txTemplate.execute(status -> {
               long now = System.currentTimeMillis();
               List<String> parts = new ArrayList<>(Arrays.asList(uidA, uidB));
               Collections.sort(parts);
               jdbc.update(
                  "INSERT IGNORE INTO conversation (conversation_id, type, participant_ids, last_seq, last_message_preview, last_message_time, dissolved, created_at, updated_at) VALUES (?, 'DIRECT', ?, 0, '', 0, 0, ?, ?)",
                  cid, String.join(",", parts), now, now
               );
               jdbc.update(
                  "INSERT IGNORE INTO user_conversation (uid, conversation_id, peer_uid, type, unread_count, last_read_seq, last_seq, last_message_preview, last_message_time, pinned, pinned_at, cleared_before_seq, hidden, mention_count, updated_at) VALUES (?, ?, ?, 'DIRECT', 0, 0, 0, '', 0, 0, 0, 0, 0, 0, ?)",
                  uidA, cid, uidB, now
               );
               jdbc.update("UPDATE user_conversation SET hidden = 0, updated_at = ? WHERE uid = ? AND conversation_id = ?", now, uidA, cid);
               jdbc.update(
                  "INSERT IGNORE INTO user_conversation (uid, conversation_id, peer_uid, type, unread_count, last_read_seq, last_seq, last_message_preview, last_message_time, pinned, pinned_at, cleared_before_seq, hidden, mention_count, updated_at) VALUES (?, ?, ?, 'DIRECT', 0, 0, 0, '', 0, 0, 0, 0, 0, 0, ?)",
                  uidB, cid, uidA, now
               );
               return this.findById(cid).orElseThrow();
            });
         }

         @Override
         public Conversation createGroupConversation(String gid, List<String> memberUids, long nowMs) {
            String cid = Conversation.groupConversationId(gid);
            List<String> parts = new ArrayList<>(new LinkedHashSet<>(memberUids == null ? List.of() : memberUids));
            Collections.sort(parts);
            return txTemplate.execute(status -> {
               jdbc.update(
                  "INSERT INTO conversation (conversation_id, type, group_id, participant_ids, last_seq, last_message_preview, last_message_time, dissolved, created_at, updated_at) VALUES (?, 'GROUP', ?, ?, 0, '', ?, 0, ?, ?) ON DUPLICATE KEY UPDATE participant_ids=VALUES(participant_ids), dissolved=0, updated_at=VALUES(updated_at)",
                  cid, gid, String.join(",", parts), nowMs, nowMs, nowMs
               );
               for (String uid : parts) {
                  jdbc.update(
                     "INSERT IGNORE INTO user_conversation (uid, conversation_id, group_id, type, unread_count, last_read_seq, last_seq, last_message_preview, last_message_time, pinned, pinned_at, cleared_before_seq, hidden, mention_count, updated_at) VALUES (?, ?, ?, 'GROUP', 0, 0, 0, '', ?, 0, 0, 0, 0, 0, ?)",
                     uid, cid, gid, nowMs, nowMs
                  );
               }
               return this.findById(cid).orElseThrow();
            });
         }

         @Override
         public void addGroupParticipant(String gid, String uid, long nowMs) {
            String cid = Conversation.groupConversationId(gid);
            txTemplate.executeWithoutResult(status -> {
               Conversation conv = this.findById(cid).orElse(null);
               long lastSeq = conv == null ? 0L : conv.getLastSeq();
               String preview = conv == null ? "" : conv.getLastMessagePreview();
               String sender = conv == null ? null : conv.getLastMessageSenderUid();
               long lastTime = conv == null ? nowMs : Math.max(conv.getLastMessageTime(), nowMs);
               Set<String> parts = new LinkedHashSet<>(conv == null || conv.getParticipantIds() == null ? List.of() : conv.getParticipantIds());
               parts.add(uid);
               jdbc.update("UPDATE conversation SET participant_ids = ?, updated_at = ? WHERE conversation_id = ?", String.join(",", parts), nowMs, cid);
               jdbc.update(
                  "INSERT INTO user_conversation (uid, conversation_id, group_id, type, unread_count, last_read_seq, last_seq, last_message_preview, last_message_sender_uid, last_message_time, pinned, pinned_at, cleared_before_seq, hidden, mention_count, updated_at) VALUES (?, ?, ?, 'GROUP', 0, ?, ?, ?, ?, ?, 0, 0, 0, 0, 0, ?) ON DUPLICATE KEY UPDATE hidden=0, unread_count=0, last_read_seq=VALUES(last_read_seq), last_seq=VALUES(last_seq), last_message_preview=VALUES(last_message_preview), last_message_sender_uid=VALUES(last_message_sender_uid), last_message_time=VALUES(last_message_time), updated_at=VALUES(updated_at)",
                  uid, cid, gid, lastSeq, lastSeq, preview, sender, lastTime, nowMs
               );
            });
         }

         @Override
         public void removeGroupParticipant(String gid, String uid) {
            String cid = Conversation.groupConversationId(gid);
            txTemplate.executeWithoutResult(status -> {
               this.findById(cid).ifPresent(conv -> {
                  List<String> next = new ArrayList<>(conv.getParticipantIds() == null ? List.of() : conv.getParticipantIds());
                  next.remove(uid);
                  jdbc.update("UPDATE conversation SET participant_ids = ?, updated_at = ? WHERE conversation_id = ?", String.join(",", next), System.currentTimeMillis(), cid);
               });
               jdbc.update("DELETE FROM user_conversation WHERE uid = ? AND conversation_id = ?", uid, cid);
            });
         }

         @Override
         public void markConversationDissolved(String conversationId, long nowMs) {
            jdbc.update("UPDATE conversation SET dissolved = 1, updated_at = ? WHERE conversation_id = ?", nowMs, conversationId);
         }

         @Override
         public Optional<UserConversation> findUserConversation(String uid, String cid) {
            return jdbc.query("SELECT * FROM user_conversation WHERE uid = ? AND conversation_id = ?", MySqlStorageConfig::mapUserConversation, uid, cid).stream().findFirst();
         }

         @Override
         public List<UserConversation> listByConversation(String cid) {
            return jdbc.query("SELECT * FROM user_conversation WHERE conversation_id = ?", MySqlStorageConfig::mapUserConversation, cid);
         }

         @Override
         public List<UserConversation> listByUser(String uid) {
            return jdbc.query(
               "SELECT * FROM user_conversation WHERE uid = ? AND hidden = 0 ORDER BY pinned DESC, pinned_at DESC, last_message_time DESC, updated_at DESC",
               MySqlStorageConfig::mapUserConversation,
               uid
            );
         }

         @Override
         public UserConversation markRead(String uid, String cid, long readSeq) {
            jdbc.update(
               "UPDATE user_conversation SET last_read_seq = LEAST(GREATEST(last_read_seq, ?), last_seq), unread_count = GREATEST(0, CAST(last_seq AS SIGNED) - CAST(LEAST(GREATEST(last_read_seq, ?), last_seq) AS SIGNED)), mention_count = CASE WHEN LEAST(GREATEST(last_read_seq, ?), last_seq) >= last_seq THEN 0 ELSE mention_count END, updated_at = ? WHERE uid = ? AND conversation_id = ?",
               readSeq, readSeq, readSeq, System.currentTimeMillis(), uid, cid
            );
            return this.findUserConversation(uid, cid).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Conversation not found"));
         }

         @Override
         public UserConversation setPinned(String uid, String cid, boolean pinned, long nowMs) {
            int updated = jdbc.update(
               "UPDATE user_conversation SET pinned = ?, pinned_at = ?, updated_at = ? WHERE uid = ? AND conversation_id = ?",
               pinned ? 1 : 0, pinned ? nowMs : 0L, nowMs, uid, cid
            );
            if (updated == 0) {
               throw new BusinessException(HttpStatus.NOT_FOUND, "Conversation not found");
            }
            return this.findUserConversation(uid, cid).orElseThrow();
         }

         @Override
         public UserConversation clearHistory(String uid, String cid, long nowMs) {
            int updated = jdbc.update(
               "UPDATE user_conversation SET cleared_before_seq = last_seq, last_read_seq = last_seq, unread_count = 0, mention_count = 0, last_message_preview = '', updated_at = ? WHERE uid = ? AND conversation_id = ?",
               nowMs, uid, cid
            );
            if (updated == 0) {
               throw new BusinessException(HttpStatus.NOT_FOUND, "Conversation not found");
            }
            return this.findUserConversation(uid, cid).orElseThrow();
         }

         @Override
         public void hideConversation(String uid, String cid, boolean clearHistory, long nowMs) {
            if (clearHistory) {
               jdbc.update(
                  "UPDATE user_conversation SET hidden = 1, pinned = 0, pinned_at = 0, unread_count = 0, mention_count = 0, last_read_seq = last_seq, cleared_before_seq = last_seq, last_message_preview = '', updated_at = ? WHERE uid = ? AND conversation_id = ?",
                  nowMs, uid, cid
               );
            } else {
               jdbc.update(
                  "UPDATE user_conversation SET hidden = 1, pinned = 0, pinned_at = 0, unread_count = 0, mention_count = 0, last_read_seq = last_seq, updated_at = ? WHERE uid = ? AND conversation_id = ?",
                  nowMs, uid, cid
               );
            }
         }

         @Override
         public void unhideConversation(String uid, String cid, long nowMs) {
            jdbc.update("UPDATE user_conversation SET hidden = 0, updated_at = ? WHERE uid = ? AND conversation_id = ? AND hidden = 1", nowMs, uid, cid);
         }
      };
   }

   @Bean
   public MessageRepository messageRepository(JdbcTemplate jdbc, TransactionTemplate txTemplate) {
      return new MessageRepository() {
         @Override
         public AppendMessageResult appendMessageAtomic(
            ChatMessage draft, List<String> participantUids, String preview, List<String> mentionedUids, long nowMs
         ) {
            String cid = draft.getConversationId();
            String senderUid = draft.getSenderUid();
            String clientMsgId = draft.getClientMsgId();
            return txTemplate.execute(status -> {
               List<ChatMessage> existing = jdbc.query(
                  "SELECT * FROM chat_message WHERE conversation_id = ? AND sender_uid = ? AND client_msg_id = ?",
                  MySqlStorageConfig::mapMessage, cid, senderUid, clientMsgId
               );
               if (!existing.isEmpty()) {
                  return new AppendMessageResult(existing.get(0), true);
               }
               Long lastSeq = jdbc.queryForObject("SELECT last_seq FROM conversation WHERE conversation_id = ? FOR UPDATE", Long.class, cid);
               long nextSeq = (lastSeq == null ? 0L : lastSeq) + 1L;
               String msgId = (draft.getMsgId() != null && !draft.getMsgId().isBlank()) ? draft.getMsgId() : UUID.randomUUID().toString();
               String safePreview = preview == null ? "" : (preview.length() <= 80 ? preview : preview.substring(0, 80));
               String mentionsStr = (mentionedUids == null || mentionedUids.isEmpty()) ? null : String.join(",", mentionedUids);
               jdbc.update(
                  "INSERT INTO chat_message (msg_id, conversation_id, seq, client_msg_id, sender_uid, receiver_uid, msg_type, content, created_at, media_id, media_url, thumbnail_url, file_name, mime_type, file_size, media_width, media_height, media_duration_ms, reply_to_msg_id, reply_to_seq, reply_to_sender_uid, reply_to_sender_name, reply_to_preview, mentioned_uids, recalled, forward_title, forward_items_json) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,0,?,?)",
                  msgId, cid, nextSeq, clientMsgId, senderUid, draft.getReceiverUid(), draft.getMsgType(),
                  draft.getContent() == null ? "" : draft.getContent(), nowMs,
                  draft.getMediaId(), draft.getMediaUrl(), draft.getThumbnailUrl(), draft.getFileName(), draft.getMimeType(),
                  draft.getFileSize(), draft.getMediaWidth(), draft.getMediaHeight(), draft.getMediaDurationMs(),
                  draft.getReplyToMsgId(), draft.getReplyToSeq(), draft.getReplyToSenderUid(), draft.getReplyToSenderName(), draft.getReplyToPreview(),
                  mentionsStr, draft.getForwardTitle(), draft.getForwardItemsJson()
               );
               jdbc.update(
                  "UPDATE conversation SET last_seq = ?, last_message_preview = ?, last_message_sender_uid = ?, last_message_time = ?, updated_at = ? WHERE conversation_id = ?",
                  nextSeq, safePreview, senderUid, nowMs, nowMs, cid
               );
               Set<String> parts = new LinkedHashSet<>(participantUids == null ? List.of() : participantUids);
               parts.add(senderUid);
               Set<String> mentionSet = new HashSet<>(mentionedUids == null ? List.of() : mentionedUids);
               boolean mentionAll = mentionSet.contains("ALL");
               boolean isSystem = "SYSTEM".equalsIgnoreCase(draft.getMsgType());
               for (String uid : parts) {
                  if (uid.equals(senderUid)) {
                     jdbc.update(
                        "UPDATE user_conversation SET last_seq = ?, last_read_seq = ?, unread_count = 0, mention_count = 0, hidden = 0, last_message_preview = ?, last_message_sender_uid = ?, last_message_time = ?, updated_at = ? WHERE uid = ? AND conversation_id = ?",
                        nextSeq, nextSeq, safePreview, senderUid, nowMs, nowMs, uid, cid
                     );
                  } else if (isSystem) {
                     jdbc.update(
                        "UPDATE user_conversation SET last_seq = ?, hidden = 0, last_message_preview = ?, last_message_sender_uid = ?, last_message_time = ?, updated_at = ? WHERE uid = ? AND conversation_id = ?",
                        nextSeq, safePreview, senderUid, nowMs, nowMs, uid, cid
                     );
                  } else {
                     int mentionInc = (mentionAll || mentionSet.contains(uid)) ? 1 : 0;
                     jdbc.update(
                        "UPDATE user_conversation SET last_seq = ?, unread_count = unread_count + 1, mention_count = mention_count + ?, hidden = 0, last_message_preview = ?, last_message_sender_uid = ?, last_message_time = ?, updated_at = ? WHERE uid = ? AND conversation_id = ?",
                        nextSeq, mentionInc, safePreview, senderUid, nowMs, nowMs, uid, cid
                     );
                  }
               }
               ChatMessage saved = ChatMessage.builder()
                  .msgId(msgId).conversationId(cid).seq(nextSeq).clientMsgId(clientMsgId)
                  .senderUid(senderUid).receiverUid(draft.getReceiverUid()).msgType(draft.getMsgType())
                  .content(draft.getContent() == null ? "" : draft.getContent()).createdAt(nowMs)
                  .mediaId(draft.getMediaId()).mediaUrl(draft.getMediaUrl()).thumbnailUrl(draft.getThumbnailUrl())
                  .fileName(draft.getFileName()).mimeType(draft.getMimeType()).fileSize(draft.getFileSize())
                  .mediaWidth(draft.getMediaWidth()).mediaHeight(draft.getMediaHeight()).mediaDurationMs(draft.getMediaDurationMs())
                  .replyToMsgId(draft.getReplyToMsgId()).replyToSeq(draft.getReplyToSeq())
                  .replyToSenderUid(draft.getReplyToSenderUid()).replyToSenderName(draft.getReplyToSenderName()).replyToPreview(draft.getReplyToPreview())
                  .mentionedUids(mentionedUids == null || mentionedUids.isEmpty() ? null : new ArrayList<>(mentionedUids))
                  .recalled(false).forwardTitle(draft.getForwardTitle()).forwardItemsJson(draft.getForwardItemsJson())
                  .build();
               return new AppendMessageResult(saved, false);
            });
         }

         @Override
         public Optional<ChatMessage> findByMsgId(String cid, String msgId) {
            return jdbc.query("SELECT * FROM chat_message WHERE conversation_id = ? AND msg_id = ?", MySqlStorageConfig::mapMessage, cid, msgId).stream().findFirst();
         }

         @Override
         public List<ChatMessage> findByMsgIds(String cid, List<String> msgIds) {
            if (msgIds == null || msgIds.isEmpty()) {
               return List.of();
            }
            String placeholders = msgIds.stream().map(id -> "?").collect(Collectors.joining(","));
            List<Object> args = new ArrayList<>();
            args.add(cid);
            args.addAll(msgIds);
            return jdbc.query(
               "SELECT * FROM chat_message WHERE conversation_id = ? AND msg_id IN (" + placeholders + ") ORDER BY seq ASC",
               MySqlStorageConfig::mapMessage, args.toArray()
            );
         }

         @Override
         public ChatMessage markRecalled(String cid, String msgId, String recalledByUid, String recalledPreview, long recalledAt) {
            return txTemplate.execute(status -> {
               ChatMessage m = this.findByMsgId(cid, msgId).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Message not found"));
               jdbc.update(
                  "UPDATE chat_message SET recalled = 1, recalled_at = ?, recalled_by_uid = ?, content = ?, media_url = NULL, thumbnail_url = NULL, forward_items_json = NULL WHERE conversation_id = ? AND msg_id = ?",
                  recalledAt, recalledByUid, recalledPreview, cid, msgId
               );
               jdbc.update(
                  "UPDATE conversation SET last_message_preview = ?, updated_at = ? WHERE conversation_id = ? AND last_seq = ?",
                  recalledPreview, recalledAt, cid, m.getSeq()
               );
               jdbc.update(
                  "UPDATE user_conversation SET last_message_preview = ?, updated_at = ? WHERE conversation_id = ? AND last_seq = ?",
                  recalledPreview, recalledAt, cid, m.getSeq()
               );
               return this.findByMsgId(cid, msgId).orElseThrow();
            });
         }

         @Override
         public List<ChatMessage> listAfterSeq(String cid, long afterSeq, long minExclusiveSeq, int limit) {
            long effectiveAfter = Math.max(afterSeq, minExclusiveSeq);
            return jdbc.query(
               "SELECT * FROM chat_message WHERE conversation_id = ? AND seq > ? ORDER BY seq ASC LIMIT ?",
               MySqlStorageConfig::mapMessage, cid, effectiveAfter, limit
            );
         }

         @Override
         public List<ChatMessage> listBeforeSeq(String cid, Long beforeSeq, long minExclusiveSeq, int limit) {
            List<ChatMessage> desc = beforeSeq == null
               ? jdbc.query("SELECT * FROM chat_message WHERE conversation_id = ? AND seq > ? ORDER BY seq DESC LIMIT ?", MySqlStorageConfig::mapMessage, cid, minExclusiveSeq, limit)
               : jdbc.query("SELECT * FROM chat_message WHERE conversation_id = ? AND seq > ? AND seq < ? ORDER BY seq DESC LIMIT ?", MySqlStorageConfig::mapMessage, cid, minExclusiveSeq, beforeSeq, limit);
            List<ChatMessage> asc = new ArrayList<>(desc);
            Collections.reverse(asc);
            return asc;
         }
      };
   }

   @Bean
   public RefreshTokenRepository refreshTokenRepository(JdbcTemplate jdbc) {
      return new RefreshTokenRepository() {
         @Override
         public void save(RefreshTokenRecord r) {
            jdbc.update(
               "INSERT INTO refresh_token (token_hash, uid, expires_at, revoked, created_at, rotated_at, device_id) VALUES (?, ?, ?, ?, ?, ?, ?)",
               r.getTokenHash(), r.getUid(), r.getExpiresAt(), r.isRevoked() ? 1 : 0, r.getCreatedAt(), r.getRotatedAt(), r.getDeviceId()
            );
         }

         @Override
         public Optional<RefreshTokenRecord> findByTokenHash(String tokenHash) {
            return jdbc.query(
               "SELECT * FROM refresh_token WHERE token_hash = ?",
               (rs, i) -> RefreshTokenRecord.builder()
                  .tokenHash(rs.getString("token_hash"))
                  .uid(rs.getString("uid"))
                  .expiresAt(rs.getLong("expires_at"))
                  .revoked(rs.getInt("revoked") != 0)
                  .createdAt(rs.getLong("created_at"))
                  .rotatedAt(rs.getLong("rotated_at"))
                  .deviceId(rs.getString("device_id"))
                  .build(),
               tokenHash
            ).stream().findFirst();
         }

         @Override
         public void markRotated(String tokenHash, long rotatedAt) {
            jdbc.update("UPDATE refresh_token SET revoked = 1, rotated_at = ? WHERE token_hash = ?", rotatedAt, tokenHash);
         }

         @Override
         public void revoke(String tokenHash) {
            jdbc.update("UPDATE refresh_token SET revoked = 1, rotated_at = 0 WHERE token_hash = ?", tokenHash);
         }

         @Override
         public void revokeAllForUser(String uid) {
            jdbc.update("UPDATE refresh_token SET revoked = 1, rotated_at = 0 WHERE uid = ?", uid);
         }

         @Override
         public void revokeAllForUserExcept(String uid, String excludeTokenHash) {
            if (excludeTokenHash == null || excludeTokenHash.isBlank()) {
               this.revokeAllForUser(uid);
               return;
            }
            jdbc.update("UPDATE refresh_token SET revoked = 1, rotated_at = 0 WHERE uid = ? AND token_hash <> ?", uid, excludeTokenHash);
         }
      };
   }

   @Bean
   public SystemConfigRepository systemConfigRepository(JdbcTemplate jdbc, TransactionTemplate txTemplate) {
      return generator -> txTemplate.execute(status -> {
         List<String> pub = jdbc.queryForList("SELECT config_value FROM system_config WHERE config_key = 'jwt_rsa_pub'", String.class);
         List<String> priv = jdbc.queryForList("SELECT config_value FROM system_config WHERE config_key = 'jwt_rsa_priv'", String.class);
         if (!pub.isEmpty() && !priv.isEmpty()) {
            return RsaKeyPairRecord.builder().publicKeyPem(pub.get(0)).privateKeyPem(priv.get(0)).updatedAt(System.currentTimeMillis()).build();
         }
         RsaKeyPairRecord kp = generator.get();
         long now = System.currentTimeMillis();
         jdbc.update("INSERT INTO system_config (config_key, config_value, updated_at) VALUES ('jwt_rsa_pub', ?, ?)", kp.getPublicKeyPem(), now);
         jdbc.update("INSERT INTO system_config (config_key, config_value, updated_at) VALUES ('jwt_rsa_priv', ?, ?)", kp.getPrivateKeyPem(), now);
         return kp;
      });
   }

   private static Conversation mapConversation(ResultSet rs, int i) throws SQLException {
      String rawParts = rs.getString("participant_ids");
      List<String> parts = (rawParts == null || rawParts.isBlank()) ? List.of() : Arrays.stream(rawParts.split(",")).filter(s -> !s.isBlank()).toList();
      return Conversation.builder()
         .conversationId(rs.getString("conversation_id"))
         .type(rs.getString("type"))
         .groupId(rs.getString("group_id"))
         .participantIds(parts)
         .lastSeq(rs.getLong("last_seq"))
         .lastMessagePreview(rs.getString("last_message_preview"))
         .lastMessageSenderUid(rs.getString("last_message_sender_uid"))
         .lastMessageTime(rs.getLong("last_message_time"))
         .dissolved(rs.getInt("dissolved") != 0)
         .createdAt(rs.getLong("created_at"))
         .updatedAt(rs.getLong("updated_at"))
         .build();
   }

   private static UserConversation mapUserConversation(ResultSet rs, int i) throws SQLException {
      return UserConversation.builder()
         .uid(rs.getString("uid"))
         .conversationId(rs.getString("conversation_id"))
         .peerUid(rs.getString("peer_uid"))
         .groupId(rs.getString("group_id"))
         .type(rs.getString("type"))
         .unreadCount(rs.getInt("unread_count"))
         .lastReadSeq(rs.getLong("last_read_seq"))
         .lastSeq(rs.getLong("last_seq"))
         .lastMessagePreview(rs.getString("last_message_preview"))
         .lastMessageSenderUid(rs.getString("last_message_sender_uid"))
         .lastMessageTime(rs.getLong("last_message_time"))
         .pinned(rs.getInt("pinned") != 0)
         .pinnedAt(rs.getLong("pinned_at"))
         .clearedBeforeSeq(rs.getLong("cleared_before_seq"))
         .hidden(rs.getInt("hidden") != 0)
         .mentionCount(rs.getInt("mention_count"))
         .updatedAt(rs.getLong("updated_at"))
         .build();
   }

   private static GroupMember mapGroupMember(ResultSet rs, int i) throws SQLException {
      String r = rs.getString("role");
      return GroupMember.builder()
         .gid(rs.getString("gid"))
         .uid(rs.getString("uid"))
         .role(r == null ? GroupMemberRole.MEMBER : GroupMemberRole.valueOf(r))
         .nicknameInGroup(rs.getString("nickname_in_group"))
         .invitedByUid(rs.getString("invited_by_uid"))
         .joinedAt(rs.getLong("joined_at"))
         .updatedAt(rs.getLong("updated_at"))
         .build();
   }

   private static GroupJoinRequest mapGroupJoinRequest(ResultSet rs, int i) throws SQLException {
      return GroupJoinRequest.builder()
         .requestId(rs.getString("request_id"))
         .gid(rs.getString("gid"))
         .applicantUid(rs.getString("applicant_uid"))
         .inviterUid(rs.getString("inviter_uid"))
         .requestType(rs.getString("request_type"))
         .reason(rs.getString("reason"))
         .status(rs.getString("status"))
         .operatorUid(rs.getString("operator_uid"))
         .createdAt(rs.getLong("created_at"))
         .handledAt(rs.getLong("handled_at"))
         .build();
   }

   private static MediaObject mapMediaObject(ResultSet rs, int i) throws SQLException {
      long completed = rs.getLong("completed_at");
      Long completedAt = rs.wasNull() ? null : completed;
      long dur = rs.getLong("duration_ms");
      Long durationMs = rs.wasNull() ? null : dur;
      int w = rs.getInt("width");
      Integer width = rs.wasNull() ? null : w;
      int h = rs.getInt("height");
      Integer height = rs.wasNull() ? null : h;
      return MediaObject.builder()
         .mediaId(rs.getString("media_id"))
         .ownerUid(rs.getString("owner_uid"))
         .kind(rs.getString("kind"))
         .fileName(rs.getString("file_name"))
         .mimeType(rs.getString("mime_type"))
         .sizeBytes(rs.getLong("size_bytes"))
         .storageBackend(rs.getString("storage_backend"))
         .objectKey(rs.getString("object_key"))
         .thumbnailKey(rs.getString("thumbnail_key"))
         .width(width).height(height).durationMs(durationMs)
         .sha256(rs.getString("sha256"))
         .status(rs.getString("status"))
         .chunkCount(rs.getInt("chunk_count"))
         .thumbChunkCount(rs.getInt("thumb_chunk_count"))
         .createdAt(rs.getLong("created_at"))
         .completedAt(completedAt)
         .build();
   }

   private static ChatMessage mapMessage(ResultSet rs, int i) throws SQLException {
      long fileSize = rs.getLong("file_size");
      Long fileSizeBox = rs.wasNull() ? null : fileSize;
      int width = rs.getInt("media_width");
      Integer widthBox = rs.wasNull() ? null : width;
      int height = rs.getInt("media_height");
      Integer heightBox = rs.wasNull() ? null : height;
      long dur = rs.getLong("media_duration_ms");
      Long durBox = rs.wasNull() ? null : dur;
      long replySeq = rs.getLong("reply_to_seq");
      Long replySeqBox = rs.wasNull() ? null : replySeq;
      long recalledAt = rs.getLong("recalled_at");
      Long recalledAtBox = rs.wasNull() ? null : recalledAt;
      String mentionsRaw = rs.getString("mentioned_uids");
      List<String> mentions = (mentionsRaw == null || mentionsRaw.isBlank()) ? null : Arrays.stream(mentionsRaw.split(",")).filter(s -> !s.isBlank()).toList();
      return ChatMessage.builder()
         .msgId(rs.getString("msg_id"))
         .conversationId(rs.getString("conversation_id"))
         .seq(rs.getLong("seq"))
         .clientMsgId(rs.getString("client_msg_id"))
         .senderUid(rs.getString("sender_uid"))
         .receiverUid(rs.getString("receiver_uid"))
         .msgType(rs.getString("msg_type"))
         .content(rs.getString("content"))
         .createdAt(rs.getLong("created_at"))
         .mediaId(rs.getString("media_id"))
         .mediaUrl(rs.getString("media_url"))
         .thumbnailUrl(rs.getString("thumbnail_url"))
         .fileName(rs.getString("file_name"))
         .mimeType(rs.getString("mime_type"))
         .fileSize(fileSizeBox)
         .mediaWidth(widthBox)
         .mediaHeight(heightBox)
         .mediaDurationMs(durBox)
         .replyToMsgId(rs.getString("reply_to_msg_id"))
         .replyToSeq(replySeqBox)
         .replyToSenderUid(rs.getString("reply_to_sender_uid"))
         .replyToSenderName(rs.getString("reply_to_sender_name"))
         .replyToPreview(rs.getString("reply_to_preview"))
         .mentionedUids(mentions)
         .recalled(rs.getInt("recalled") != 0)
         .recalledAt(recalledAtBox)
         .recalledByUid(rs.getString("recalled_by_uid"))
         .forwardTitle(rs.getString("forward_title"))
         .forwardItemsJson(rs.getString("forward_items_json"))
         .build();
   }
}
