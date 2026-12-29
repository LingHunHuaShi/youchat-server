package com.zzh.youchatbackend.common.storage.firestore;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.WriteBatch;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.ConversationRepository;
import com.zzh.youchatbackend.module.chat.entity.po.Conversation;
import com.zzh.youchatbackend.module.chat.entity.po.UserConversation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = {"youchat.storage.type"}, havingValue = "firestore", matchIfMissing = true)
public class FirestoreConversationRepository implements ConversationRepository {
   static final String CONV_COLLECTION = "conversations";
   static final String USER_CONV_COLLECTION = "user_conversations";
   private final Firestore firestore;

   public FirestoreConversationRepository(Firestore firestore) {
      this.firestore = firestore;
   }

   static String userConvDocId(String uid, String conversationId) {
      return FirestoreSupport.safeDocId(uid + "_" + conversationId);
   }

   @Override
   public Optional<Conversation> findById(String conversationId) {
      if (conversationId == null || conversationId.isBlank()) {
         return Optional.empty();
      }
      try {
         DocumentSnapshot doc = this.firestore.collection(CONV_COLLECTION).document(conversationId).get().get();
         return doc.exists() && doc.getData() != null ? Optional.of(toConversation(doc.getData())) : Optional.empty();
      } catch (ExecutionException | InterruptedException var3) {
         throw this.error("findById", var3);
      }
   }

   @Override
   public Conversation getOrCreateDirect(String uidA, String uidB) {
      String cid = Conversation.directConversationId(uidA, uidB);
      DocumentReference convRef = this.firestore.collection(CONV_COLLECTION).document(cid);
      DocumentReference ucARef = this.firestore.collection(USER_CONV_COLLECTION).document(userConvDocId(uidA, cid));
      DocumentReference ucBRef = this.firestore.collection(USER_CONV_COLLECTION).document(userConvDocId(uidB, cid));

      try {
         return this.firestore.<Conversation>runTransaction(tx -> {
            DocumentSnapshot convSnap = tx.get(convRef).get();
            DocumentSnapshot ucASnap = tx.get(ucARef).get();
            DocumentSnapshot ucBSnap = tx.get(ucBRef).get();
            long now = System.currentTimeMillis();
            Conversation conv;
            if (convSnap.exists() && convSnap.getData() != null) {
               conv = toConversation(convSnap.getData());
            } else {
               List<String> participants = new ArrayList<>(Arrays.asList(uidA, uidB));
               Collections.sort(participants);
               conv = Conversation.builder()
                  .conversationId(cid)
                  .type("DIRECT")
                  .participantIds(participants)
                  .lastSeq(0L)
                  .lastMessagePreview("")
                  .lastMessageSenderUid(null)
                  .lastMessageTime(0L)
                  .dissolved(false)
                  .createdAt(now)
                  .updatedAt(now)
                  .build();
               tx.set(convRef, toMap(conv));
            }

            if (!ucASnap.exists()) {
               tx.set(ucARef, toUserConvMap(
                  UserConversation.builder()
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
               ));
            } else if (ucASnap.getData() != null) {
               UserConversation ucA = toUserConversation(ucASnap.getData());
               if (ucA.isHidden()) {
                  ucA.setHidden(false);
                  ucA.setUpdatedAt(now);
                  tx.set(ucARef, toUserConvMap(ucA));
               }
            }

            if (!ucBSnap.exists()) {
               tx.set(ucBRef, toUserConvMap(
                  UserConversation.builder()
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
               ));
            }
            return conv;
         }).get();
      } catch (ExecutionException | InterruptedException var8) {
         throw this.error("getOrCreateDirect", var8);
      }
   }

   @Override
   public Conversation createGroupConversation(String gid, List<String> memberUids, long nowMs) {
      String cid = Conversation.groupConversationId(gid);
      Set<String> unique = new LinkedHashSet<>();
      if (memberUids != null) {
         unique.addAll(memberUids);
      }
      List<String> participants = new ArrayList<>(unique);
      Collections.sort(participants);

      Conversation conv = Conversation.builder()
         .conversationId(cid)
         .type("GROUP")
         .groupId(gid)
         .participantIds(participants)
         .lastSeq(0L)
         .lastMessagePreview("")
         .lastMessageTime(nowMs)
         .dissolved(false)
         .createdAt(nowMs)
         .updatedAt(nowMs)
         .build();

      try {
         this.firestore.collection(CONV_COLLECTION).document(cid).set(toMap(conv)).get();
         for (int i = 0; i < participants.size(); i += 400) {
            WriteBatch batch = this.firestore.batch();
            int end = Math.min(i + 400, participants.size());
            for (int j = i; j < end; j++) {
               String uid = participants.get(j);
               UserConversation uc = UserConversation.builder()
                  .uid(uid)
                  .conversationId(cid)
                  .groupId(gid)
                  .type("GROUP")
                  .unreadCount(0)
                  .lastReadSeq(0L)
                  .lastSeq(0L)
                  .lastMessagePreview("")
                  .lastMessageTime(nowMs)
                  .updatedAt(nowMs)
                  .build();
               batch.set(this.firestore.collection(USER_CONV_COLLECTION).document(userConvDocId(uid, cid)), toUserConvMap(uc));
            }
            batch.commit().get();
         }
         return conv;
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("createGroupConversation", e);
      }
   }

   @Override
   public void addGroupParticipant(String gid, String uid, long nowMs) {
      String cid = Conversation.groupConversationId(gid);
      DocumentReference convRef = this.firestore.collection(CONV_COLLECTION).document(cid);
      DocumentReference ucRef = this.firestore.collection(USER_CONV_COLLECTION).document(userConvDocId(uid, cid));
      try {
         this.firestore.runTransaction(tx -> {
            DocumentSnapshot convSnap = tx.get(convRef).get();
            DocumentSnapshot ucSnap = tx.get(ucRef).get();
            Conversation conv = convSnap.exists() && convSnap.getData() != null
               ? toConversation(convSnap.getData())
               : Conversation.builder()
                  .conversationId(cid)
                  .type("GROUP")
                  .groupId(gid)
                  .participantIds(new ArrayList<>())
                  .lastSeq(0L)
                  .createdAt(nowMs)
                  .updatedAt(nowMs)
                  .build();
            Set<String> participants = new LinkedHashSet<>(conv.getParticipantIds() == null ? List.of() : conv.getParticipantIds());
            participants.add(uid);
            conv.setParticipantIds(new ArrayList<>(participants));
            conv.setUpdatedAt(nowMs);
            tx.set(convRef, toMap(conv));

            UserConversation uc = ucSnap.exists() && ucSnap.getData() != null
               ? toUserConversation(ucSnap.getData())
               : UserConversation.builder().uid(uid).conversationId(cid).groupId(gid).type("GROUP").build();
            uc.setGroupId(gid);
            uc.setType("GROUP");
            uc.setHidden(false);
            uc.setUnreadCount(0);
            uc.setLastReadSeq(conv.getLastSeq());
            uc.setLastSeq(conv.getLastSeq());
            uc.setLastMessagePreview(conv.getLastMessagePreview());
            uc.setLastMessageSenderUid(conv.getLastMessageSenderUid());
            uc.setLastMessageTime(Math.max(conv.getLastMessageTime(), nowMs));
            uc.setUpdatedAt(nowMs);
            tx.set(ucRef, toUserConvMap(uc));
            return null;
         }).get();
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("addGroupParticipant", e);
      }
   }

   @Override
   public void removeGroupParticipant(String gid, String uid) {
      String cid = Conversation.groupConversationId(gid);
      DocumentReference convRef = this.firestore.collection(CONV_COLLECTION).document(cid);
      DocumentReference ucRef = this.firestore.collection(USER_CONV_COLLECTION).document(userConvDocId(uid, cid));
      try {
         this.firestore.runTransaction(tx -> {
            DocumentSnapshot convSnap = tx.get(convRef).get();
            if (convSnap.exists() && convSnap.getData() != null) {
               Conversation conv = toConversation(convSnap.getData());
               List<String> next = new ArrayList<>(conv.getParticipantIds() == null ? List.of() : conv.getParticipantIds());
               next.remove(uid);
               conv.setParticipantIds(next);
               conv.setUpdatedAt(System.currentTimeMillis());
               tx.set(convRef, toMap(conv));
            }
            tx.delete(ucRef);
            return null;
         }).get();
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("removeGroupParticipant", e);
      }
   }

   @Override
   public void markConversationDissolved(String conversationId, long nowMs) {
      DocumentReference convRef = this.firestore.collection(CONV_COLLECTION).document(conversationId);
      try {
         this.firestore.runTransaction(tx -> {
            DocumentSnapshot snap = tx.get(convRef).get();
            if (snap.exists() && snap.getData() != null) {
               Conversation conv = toConversation(snap.getData());
               conv.setDissolved(true);
               conv.setUpdatedAt(nowMs);
               tx.set(convRef, toMap(conv));
            }
            return null;
         }).get();
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("markConversationDissolved", e);
      }
   }

   @Override
   public Optional<UserConversation> findUserConversation(String uid, String conversationId) {
      try {
         DocumentSnapshot snap = this.firestore.collection(USER_CONV_COLLECTION).document(userConvDocId(uid, conversationId)).get().get();
         return snap.exists() && snap.getData() != null ? Optional.of(toUserConversation(snap.getData())) : Optional.empty();
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("findUserConversation", e);
      }
   }

   @Override
   public List<UserConversation> listByConversation(String conversationId) {
      try {
         List<QueryDocumentSnapshot> docs = this.firestore.collection(USER_CONV_COLLECTION).whereEqualTo("conversationId", conversationId).get().get().getDocuments();
         List<UserConversation> list = new ArrayList<>(docs.size());
         for (QueryDocumentSnapshot doc : docs) {
            list.add(toUserConversation(doc.getData()));
         }
         return list;
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("listByConversation", e);
      }
   }

   @Override
   public List<UserConversation> listByUser(String uid) {
      try {
         List<QueryDocumentSnapshot> docs = this.firestore.collection(USER_CONV_COLLECTION).whereEqualTo("uid", uid).get().get().getDocuments();
         List<UserConversation> list = new ArrayList<>(docs.size());
         for (QueryDocumentSnapshot doc : docs) {
            UserConversation uc = toUserConversation(doc.getData());
            if (!uc.isHidden()) {
               list.add(uc);
            }
         }
         list.sort(
            Comparator.comparing(UserConversation::isPinned).reversed()
               .thenComparing(Comparator.comparingLong(UserConversation::getPinnedAt).reversed())
               .thenComparing(Comparator.comparingLong(UserConversation::getLastMessageTime).reversed())
               .thenComparing(Comparator.comparingLong(UserConversation::getUpdatedAt).reversed())
         );
         return list;
      } catch (ExecutionException | InterruptedException var6) {
         throw this.error("listByUser", var6);
      }
   }

   @Override
   public UserConversation markRead(String uid, String conversationId, long readSeq) {
      DocumentReference ucRef = this.firestore.collection(USER_CONV_COLLECTION).document(userConvDocId(uid, conversationId));
      try {
         return this.firestore.<UserConversation>runTransaction(tx -> {
            DocumentSnapshot snap = tx.get(ucRef).get();
            if (snap.exists() && snap.getData() != null) {
               UserConversation uc = toUserConversation(snap.getData());
               long effectiveRead = Math.min(Math.max(uc.getLastReadSeq(), readSeq), uc.getLastSeq());
               uc.setLastReadSeq(effectiveRead);
               int unread = effectiveRead >= uc.getLastSeq() ? 0 : (int)Math.min((long)uc.getUnreadCount(), uc.getLastSeq() - effectiveRead);
               uc.setUnreadCount(unread);
               if (effectiveRead >= uc.getLastSeq() || unread == 0) {
                  uc.setMentionCount(0);
               }
               uc.setUpdatedAt(System.currentTimeMillis());
               tx.set(ucRef, toUserConvMap(uc));
               return uc;
            } else {
               throw new BusinessException(HttpStatus.NOT_FOUND, "Conversation not found");
            }
         }).get();
      } catch (ExecutionException | InterruptedException var9) {
         if (var9.getCause() instanceof BusinessException be) {
            throw be;
         }
         throw this.error("markRead", var9);
      }
   }

   @Override
   public UserConversation setPinned(String uid, String conversationId, boolean pinned, long nowMs) {
      DocumentReference ucRef = this.firestore.collection(USER_CONV_COLLECTION).document(userConvDocId(uid, conversationId));
      try {
         return this.firestore.<UserConversation>runTransaction(tx -> {
            DocumentSnapshot snap = tx.get(ucRef).get();
            if (!snap.exists() || snap.getData() == null) {
               throw new BusinessException(HttpStatus.NOT_FOUND, "Conversation not found");
            }
            UserConversation uc = toUserConversation(snap.getData());
            uc.setPinned(pinned);
            uc.setPinnedAt(pinned ? nowMs : 0L);
            uc.setUpdatedAt(nowMs);
            tx.set(ucRef, toUserConvMap(uc));
            return uc;
         }).get();
      } catch (ExecutionException | InterruptedException e) {
         if (e.getCause() instanceof BusinessException be) {
            throw be;
         }
         throw this.error("setPinned", e);
      }
   }

   @Override
   public UserConversation clearHistory(String uid, String conversationId, long nowMs) {
      DocumentReference ucRef = this.firestore.collection(USER_CONV_COLLECTION).document(userConvDocId(uid, conversationId));
      try {
         return this.firestore.<UserConversation>runTransaction(tx -> {
            DocumentSnapshot snap = tx.get(ucRef).get();
            if (!snap.exists() || snap.getData() == null) {
               throw new BusinessException(HttpStatus.NOT_FOUND, "Conversation not found");
            }
            UserConversation uc = toUserConversation(snap.getData());
            uc.setClearedBeforeSeq(uc.getLastSeq());
            uc.setLastReadSeq(uc.getLastSeq());
            uc.setUnreadCount(0);
            uc.setMentionCount(0);
            uc.setLastMessagePreview("");
            uc.setUpdatedAt(nowMs);
            tx.set(ucRef, toUserConvMap(uc));
            return uc;
         }).get();
      } catch (ExecutionException | InterruptedException e) {
         if (e.getCause() instanceof BusinessException be) {
            throw be;
         }
         throw this.error("clearHistory", e);
      }
   }

   @Override
   public void hideConversation(String uid, String conversationId, boolean clearHistory, long nowMs) {
      DocumentReference ucRef = this.firestore.collection(USER_CONV_COLLECTION).document(userConvDocId(uid, conversationId));
      try {
         this.firestore.runTransaction(tx -> {
            DocumentSnapshot snap = tx.get(ucRef).get();
            if (!snap.exists() || snap.getData() == null) {
               return null;
            }
            UserConversation uc = toUserConversation(snap.getData());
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
            tx.set(ucRef, toUserConvMap(uc));
            return null;
         }).get();
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("hideConversation", e);
      }
   }

   @Override
   public void unhideConversation(String uid, String conversationId, long nowMs) {
      DocumentReference ucRef = this.firestore.collection(USER_CONV_COLLECTION).document(userConvDocId(uid, conversationId));
      try {
         this.firestore.runTransaction(tx -> {
            DocumentSnapshot snap = tx.get(ucRef).get();
            if (snap.exists() && snap.getData() != null) {
               UserConversation uc = toUserConversation(snap.getData());
               if (uc.isHidden()) {
                  uc.setHidden(false);
                  uc.setUpdatedAt(nowMs);
                  tx.set(ucRef, toUserConvMap(uc));
               }
            }
            return null;
         }).get();
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("unhideConversation", e);
      }
   }

   static Map<String, Object> toMap(Conversation c) {
      Map<String, Object> map = new HashMap<>();
      map.put("conversationId", c.getConversationId());
      map.put("type", c.getType());
      map.put("groupId", c.getGroupId());
      map.put("participantIds", c.getParticipantIds());
      map.put("lastSeq", c.getLastSeq());
      map.put("lastMessagePreview", c.getLastMessagePreview());
      map.put("lastMessageSenderUid", c.getLastMessageSenderUid());
      map.put("lastMessageTime", c.getLastMessageTime());
      map.put("dissolved", c.isDissolved());
      map.put("createdAt", c.getCreatedAt());
      map.put("updatedAt", c.getUpdatedAt());
      return map;
   }

   static Conversation toConversation(Map<String, Object> data) {
      List<String> participants = data.get("participantIds") instanceof List<?> l ? l.stream().map(Object::toString).toList() : List.of();
      return Conversation.builder()
         .conversationId(FirestoreSupport.getString(data, "conversationId"))
         .type(FirestoreSupport.getString(data, "type"))
         .groupId(FirestoreSupport.getString(data, "groupId"))
         .participantIds(participants)
         .lastSeq(FirestoreSupport.getLong(data, "lastSeq", 0L))
         .lastMessagePreview(FirestoreSupport.getString(data, "lastMessagePreview"))
         .lastMessageSenderUid(FirestoreSupport.getString(data, "lastMessageSenderUid"))
         .lastMessageTime(FirestoreSupport.getLong(data, "lastMessageTime", 0L))
         .dissolved(FirestoreSupport.getBoolean(data, "dissolved", false))
         .createdAt(FirestoreSupport.getLong(data, "createdAt", 0L))
         .updatedAt(FirestoreSupport.getLong(data, "updatedAt", 0L))
         .build();
   }

   static Map<String, Object> toUserConvMap(UserConversation uc) {
      Map<String, Object> map = new HashMap<>();
      map.put("uid", uc.getUid());
      map.put("conversationId", uc.getConversationId());
      map.put("peerUid", uc.getPeerUid());
      map.put("groupId", uc.getGroupId());
      map.put("type", uc.getType());
      map.put("unreadCount", uc.getUnreadCount());
      map.put("lastReadSeq", uc.getLastReadSeq());
      map.put("lastSeq", uc.getLastSeq());
      map.put("lastMessagePreview", uc.getLastMessagePreview());
      map.put("lastMessageSenderUid", uc.getLastMessageSenderUid());
      map.put("lastMessageTime", uc.getLastMessageTime());
      map.put("pinned", uc.isPinned());
      map.put("pinnedAt", uc.getPinnedAt());
      map.put("clearedBeforeSeq", uc.getClearedBeforeSeq());
      map.put("hidden", uc.isHidden());
      map.put("mentionCount", uc.getMentionCount());
      map.put("updatedAt", uc.getUpdatedAt());
      return map;
   }

   static UserConversation toUserConversation(Map<String, Object> data) {
      return UserConversation.builder()
         .uid(FirestoreSupport.getString(data, "uid"))
         .conversationId(FirestoreSupport.getString(data, "conversationId"))
         .peerUid(FirestoreSupport.getString(data, "peerUid"))
         .groupId(FirestoreSupport.getString(data, "groupId"))
         .type(FirestoreSupport.getString(data, "type"))
         .unreadCount(FirestoreSupport.getInt(data, "unreadCount", 0))
         .lastReadSeq(FirestoreSupport.getLong(data, "lastReadSeq", 0L))
         .lastSeq(FirestoreSupport.getLong(data, "lastSeq", 0L))
         .lastMessagePreview(FirestoreSupport.getString(data, "lastMessagePreview"))
         .lastMessageSenderUid(FirestoreSupport.getString(data, "lastMessageSenderUid"))
         .lastMessageTime(FirestoreSupport.getLong(data, "lastMessageTime", 0L))
         .pinned(FirestoreSupport.getBoolean(data, "pinned", false))
         .pinnedAt(FirestoreSupport.getLong(data, "pinnedAt", 0L))
         .clearedBeforeSeq(FirestoreSupport.getLong(data, "clearedBeforeSeq", 0L))
         .hidden(FirestoreSupport.getBoolean(data, "hidden", false))
         .mentionCount(FirestoreSupport.getInt(data, "mentionCount", 0))
         .updatedAt(FirestoreSupport.getLong(data, "updatedAt", 0L))
         .build();
   }

   private BusinessException error(String op, Exception e) {
      if (e instanceof InterruptedException) {
         Thread.currentThread().interrupt();
      }
      return new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Firestore error during conversation " + op, e);
   }
}
