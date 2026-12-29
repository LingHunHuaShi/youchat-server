package com.zzh.youchatbackend.common.storage.mysql;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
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
import com.zzh.youchatbackend.module.chat.mapper.ContactApplyMapper;
import com.zzh.youchatbackend.module.chat.mapper.ContactMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
@ConditionalOnProperty(
   name = {"youchat.storage.type"},
   havingValue = "mysql"
)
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
            } else {
               LambdaQueryWrapper<User> qw = new LambdaQueryWrapper<>();
               qw.eq(User::getEmail, email.trim().toLowerCase(Locale.ROOT));
               return Optional.ofNullable(userMapper.selectOne(qw));
            }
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
            if (keyword != null && !keyword.isBlank()) {
               String kw = keyword.trim();
               LambdaQueryWrapper<User> qw = new LambdaQueryWrapper<>();
               qw.eq(User::getUid, kw).or().like(User::getNickName, kw).or().like(User::getEmail, kw);
               qw.last("LIMIT " + Math.max(1, limit));
               return userMapper.selectList(qw);
            } else {
               return List.of();
            }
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
   public ContactRepository contactRepository(ContactMapper mapper) {
      return new ContactRepository() {
         @Override
         public Optional<Contact> find(String uid, String contactId) {
            return Optional.ofNullable(
               mapper.selectOne((new LambdaQueryWrapper<Contact>().eq(Contact::getUid, uid)).eq(Contact::getContactId, contactId))
            );
         }

         @Override
         public List<Contact> listByUid(String uid) {
            return mapper.selectList(new LambdaQueryWrapper<Contact>().eq(Contact::getUid, uid));
         }

         @Override
         public Contact upsert(Contact contact) {
            if (this.find(contact.getUid(), contact.getContactId()).isPresent()) {
               mapper.update(
                  contact,
                  (new LambdaQueryWrapper<Contact>().eq(Contact::getUid, contact.getUid()))
                     .eq(Contact::getContactId, contact.getContactId())
               );
            } else {
               mapper.insert(contact);
            }

            return contact;
         }

         @Override
         public void delete(String uid, String contactId) {
            mapper.delete((new LambdaQueryWrapper<Contact>().eq(Contact::getUid, uid)).eq(Contact::getContactId, contactId));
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
            return Optional.ofNullable(mapper.selectById(Long.valueOf(applyId)));
         }

         @Override
         public Optional<ContactApply> findPending(String applicantId, String contactId) {
            return Optional.ofNullable(
               mapper.selectOne(
                  ((new LambdaQueryWrapper<ContactApply>().eq(ContactApply::getApplicantId, applicantId))
                        .eq(ContactApply::getContactId, contactId))
                     .eq(ContactApply::getStatus, ContactApplyStatusEnum.NOT_OPERATED)
               )
            );
         }

         @Override
         public List<ContactApply> listIncoming(String contactId) {
            return mapper.selectList(
               (new LambdaQueryWrapper<ContactApply>().eq(ContactApply::getContactId, contactId))
                  .orderByDesc(ContactApply::getApplyTime)
            );
         }

         @Override
         public List<ContactApply> listOutgoing(String applicantId) {
            return mapper.selectList(
               (new LambdaQueryWrapper<ContactApply>().eq(ContactApply::getApplicantId, applicantId))
                  .orderByDesc(ContactApply::getApplyTime)
            );
         }

         @Override
         public ContactApply updateStatus(long applyId, ContactApplyStatusEnum status, String operatorId) {
            mapper.update(
               null,
               ((new LambdaUpdateWrapper<ContactApply>().eq(ContactApply::getApplyId, Long.valueOf(applyId)))
                     .set(ContactApply::getStatus, status))
                  .set(ContactApply::getOperatorId, operatorId)
            );
            return this.findById(applyId).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Friend request not found"));
         }
      };
   }

   @Bean
   public ConversationRepository conversationRepository(JdbcTemplate jdbc, TransactionTemplate txTemplate) {
      return new ConversationRepository() {
         @Override
         public Optional<Conversation> findById(String cid) {
            List<Conversation> list = jdbc.query(
               "SELECT * FROM conversation WHERE conversation_id = ?",
               (rs, i) -> Conversation.builder()
                     .conversationId(rs.getString("conversation_id"))
                     .type(rs.getString("type"))
                     .participantIds(Arrays.asList(rs.getString("participant_ids").split(",")))
                     .lastSeq(rs.getLong("last_seq"))
                     .lastMessagePreview(rs.getString("last_message_preview"))
                     .lastMessageSenderUid(rs.getString("last_message_sender_uid"))
                     .lastMessageTime(rs.getLong("last_message_time"))
                     .createdAt(rs.getLong("created_at"))
                     .updatedAt(rs.getLong("updated_at"))
                     .build(),
               cid
            );
            return list.stream().findFirst();
         }

         @Override
         public Conversation getOrCreateDirect(String uidA, String uidB) {
            String cid = Conversation.directConversationId(uidA, uidB);
            return txTemplate.execute(
               status -> {
                  long now = System.currentTimeMillis();
                  List<String> parts = new ArrayList<>(Arrays.asList(uidA, uidB));
                  Collections.sort(parts);
                  jdbc.update(
                     "INSERT IGNORE INTO conversation (conversation_id, type, participant_ids, last_seq, last_message_preview, last_message_time, created_at, updated_at) VALUES (?, 'DIRECT', ?, 0, '', 0, ?, ?)",
                     cid,
                     String.join(",", parts),
                     now,
                     now
                  );
                  jdbc.update(
                     "INSERT IGNORE INTO user_conversation (uid, conversation_id, peer_uid, type, unread_count, last_read_seq, last_seq, last_message_preview, last_message_time, updated_at) VALUES (?, ?, ?, 'DIRECT', 0, 0, 0, '', 0, ?)",
                     uidA,
                     cid,
                     uidB,
                     now
                  );
                  jdbc.update(
                     "INSERT IGNORE INTO user_conversation (uid, conversation_id, peer_uid, type, unread_count, last_read_seq, last_seq, last_message_preview, last_message_time, updated_at) VALUES (?, ?, ?, 'DIRECT', 0, 0, 0, '', 0, ?)",
                     uidB,
                     cid,
                     uidA,
                     now
                  );
                  return this.findById(cid).orElseThrow();
               }
            );
         }

         @Override
         public List<UserConversation> listByUser(String uid) {
            return jdbc.query(
               "SELECT * FROM user_conversation WHERE uid = ? ORDER BY last_message_time DESC, updated_at DESC",
               (rs, i) -> UserConversation.builder()
                     .uid(rs.getString("uid"))
                     .conversationId(rs.getString("conversation_id"))
                     .peerUid(rs.getString("peer_uid"))
                     .type(rs.getString("type"))
                     .unreadCount(rs.getInt("unread_count"))
                     .lastReadSeq(rs.getLong("last_read_seq"))
                     .lastSeq(rs.getLong("last_seq"))
                     .lastMessagePreview(rs.getString("last_message_preview"))
                     .lastMessageSenderUid(rs.getString("last_message_sender_uid"))
                     .lastMessageTime(rs.getLong("last_message_time"))
                     .updatedAt(rs.getLong("updated_at"))
                     .build(),
               uid
            );
         }

         @Override
         public UserConversation markRead(String uid, String cid, long readSeq) {
            jdbc.update(
               "UPDATE user_conversation SET last_read_seq = LEAST(GREATEST(last_read_seq, ?), last_seq), unread_count = GREATEST(0, CAST(last_seq AS SIGNED) - CAST(LEAST(GREATEST(last_read_seq, ?), last_seq) AS SIGNED)), updated_at = ? WHERE uid = ? AND conversation_id = ?",
               readSeq,
               readSeq,
               System.currentTimeMillis(),
               uid,
               cid
            );
            return this.listByUser(uid)
               .stream()
               .filter(uc -> cid.equals(uc.getConversationId()))
               .findFirst()
               .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Conversation not found"));
         }
      };
   }

   @Bean
   public MessageRepository messageRepository(JdbcTemplate jdbc, TransactionTemplate txTemplate) {
      return new MessageRepository() {
         @Override
         public AppendMessageResult appendDirectMessageAtomic(
            String cid, String senderUid, String receiverUid, String clientMsgId, String msgType, String content, long nowMs
         ) {
            return txTemplate.execute(
               status -> {
                  List<ChatMessage> existing = jdbc.query(
                     "SELECT * FROM chat_message WHERE conversation_id = ? AND sender_uid = ? AND client_msg_id = ?",
                     MySqlStorageConfig::mapMessage,
                     cid,
                     senderUid,
                     clientMsgId
                  );
                  if (!existing.isEmpty()) {
                     return new AppendMessageResult(existing.get(0), true);
                  } else {
                     Long lastSeq = jdbc.queryForObject("SELECT last_seq FROM conversation WHERE conversation_id = ? FOR UPDATE", Long.class, cid);
                     long nextSeq = (lastSeq == null ? 0L : lastSeq) + 1L;
                     String msgId = UUID.randomUUID().toString();
                     String preview = content == null ? "" : (content.length() <= 60 ? content : content.substring(0, 60));
                     jdbc.update(
                        "INSERT INTO chat_message (msg_id, conversation_id, seq, client_msg_id, sender_uid, receiver_uid, msg_type, content, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        msgId,
                        cid,
                        nextSeq,
                        clientMsgId,
                        senderUid,
                        receiverUid,
                        msgType,
                        content,
                        nowMs
                     );
                     jdbc.update(
                        "UPDATE conversation SET last_seq = ?, last_message_preview = ?, last_message_sender_uid = ?, last_message_time = ?, updated_at = ? WHERE conversation_id = ?",
                        nextSeq,
                        preview,
                        senderUid,
                        nowMs,
                        nowMs,
                        cid
                     );
                     jdbc.update(
                        "UPDATE user_conversation SET last_seq = ?, last_read_seq = ?, unread_count = 0, last_message_preview = ?, last_message_sender_uid = ?, last_message_time = ?, updated_at = ? WHERE uid = ? AND conversation_id = ?",
                        nextSeq,
                        nextSeq,
                        preview,
                        senderUid,
                        nowMs,
                        nowMs,
                        senderUid,
                        cid
                     );
                     jdbc.update(
                        "UPDATE user_conversation SET last_seq = ?, unread_count = unread_count + 1, last_message_preview = ?, last_message_sender_uid = ?, last_message_time = ?, updated_at = ? WHERE uid = ? AND conversation_id = ?",
                        nextSeq,
                        preview,
                        senderUid,
                        nowMs,
                        nowMs,
                        receiverUid,
                        cid
                     );
                     return new AppendMessageResult(
                        ChatMessage.builder()
                           .msgId(msgId)
                           .conversationId(cid)
                           .seq(nextSeq)
                           .clientMsgId(clientMsgId)
                           .senderUid(senderUid)
                           .receiverUid(receiverUid)
                           .msgType(msgType)
                           .content(content)
                           .createdAt(nowMs)
                           .build(),
                        false
                     );
                  }
               }
            );
         }

         @Override
         public List<ChatMessage> listAfterSeq(String cid, long afterSeq, int limit) {
            return jdbc.query(
               "SELECT * FROM chat_message WHERE conversation_id = ? AND seq > ? ORDER BY seq ASC LIMIT ?",
               MySqlStorageConfig::mapMessage,
               cid,
               afterSeq,
               limit
            );
         }

         @Override
         public List<ChatMessage> listBeforeSeq(String cid, Long beforeSeq, int limit) {
            List<ChatMessage> desc = beforeSeq == null
               ? jdbc.query("SELECT * FROM chat_message WHERE conversation_id = ? ORDER BY seq DESC LIMIT ?", MySqlStorageConfig::mapMessage, cid, limit)
               : jdbc.query(
                  "SELECT * FROM chat_message WHERE conversation_id = ? AND seq < ? ORDER BY seq DESC LIMIT ?",
                  MySqlStorageConfig::mapMessage,
                  cid,
                  beforeSeq,
                  limit
               );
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
               "INSERT INTO refresh_token (token_hash, uid, expires_at, revoked, created_at) VALUES (?, ?, ?, ?, ?)",
               r.getTokenHash(),
               r.getUid(),
               r.getExpiresAt(),
               r.isRevoked() ? 1 : 0,
               r.getCreatedAt()
            );
         }

         @Override
         public Optional<RefreshTokenRecord> findByTokenHash(String tokenHash) {
            List<RefreshTokenRecord> list = jdbc.query(
               "SELECT * FROM refresh_token WHERE token_hash = ?",
               (rs, i) -> RefreshTokenRecord.builder()
                     .tokenHash(rs.getString("token_hash"))
                     .uid(rs.getString("uid"))
                     .expiresAt(rs.getLong("expires_at"))
                     .revoked(rs.getInt("revoked") != 0)
                     .createdAt(rs.getLong("created_at"))
                     .build(),
               tokenHash
            );
            return list.stream().findFirst();
         }

         @Override
         public void revoke(String tokenHash) {
            jdbc.update("UPDATE refresh_token SET revoked = 1 WHERE token_hash = ?", tokenHash);
         }

         @Override
         public void revokeAllForUser(String uid) {
            jdbc.update("UPDATE refresh_token SET revoked = 1 WHERE uid = ?", uid);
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
            } else {
               RsaKeyPairRecord kp = (RsaKeyPairRecord)generator.get();
               long now = System.currentTimeMillis();
               jdbc.update("INSERT INTO system_config (config_key, config_value, updated_at) VALUES ('jwt_rsa_pub', ?, ?)", kp.getPublicKeyPem(), now);
               jdbc.update("INSERT INTO system_config (config_key, config_value, updated_at) VALUES ('jwt_rsa_priv', ?, ?)", kp.getPrivateKeyPem(), now);
               return kp;
            }
         });
   }

   private static ChatMessage mapMessage(ResultSet rs, int i) throws SQLException {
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
         .build();
   }
}
