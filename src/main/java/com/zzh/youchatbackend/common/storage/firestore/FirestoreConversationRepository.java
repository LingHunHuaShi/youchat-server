package com.zzh.youchatbackend.common.storage.firestore;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.ConversationRepository;
import com.zzh.youchatbackend.module.chat.entity.po.Conversation;
import com.zzh.youchatbackend.module.chat.entity.po.UserConversation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(
   name = {"youchat.storage.type"},
   havingValue = "firestore",
   matchIfMissing = true
)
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
      try {
         DocumentSnapshot doc = this.firestore.collection("conversations").document(conversationId).get().get();
         return doc.exists() ? Optional.of(toConversation(doc.getData())) : Optional.empty();
      } catch (ExecutionException | InterruptedException var3) {
         throw this.error("findById", var3);
      }
   }

   @Override
   public Conversation getOrCreateDirect(String uidA, String uidB) {
      String cid = Conversation.directConversationId(uidA, uidB);
      DocumentReference convRef = this.firestore.collection("conversations").document(cid);
      DocumentReference ucARef = this.firestore.collection("user_conversations").document(userConvDocId(uidA, cid));
      DocumentReference ucBRef = this.firestore.collection("user_conversations").document(userConvDocId(uidB, cid));

      try {
         return this.firestore
            .<Conversation>runTransaction(
               tx -> {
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
                        .createdAt(now)
                        .updatedAt(now)
                        .build();
                     tx.set(convRef, toMap(conv));
                  }

                  if (!ucASnap.exists()) {
                     tx.set(
                        ucARef,
                        toUserConvMap(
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
                        )
                     );
                  }

                  if (!ucBSnap.exists()) {
                     tx.set(
                        ucBRef,
                        toUserConvMap(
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
                        )
                     );
                  }

                  return conv;
               }
            )
            .get();
      } catch (ExecutionException | InterruptedException var8) {
         throw this.error("getOrCreateDirect", var8);
      }
   }

   @Override
   public List<UserConversation> listByUser(String uid) {
      try {
         List<QueryDocumentSnapshot> docs = this.firestore.collection("user_conversations").whereEqualTo("uid", uid).get().get().getDocuments();
         List<UserConversation> list = new ArrayList<>(docs.size());

         for (QueryDocumentSnapshot doc : docs) {
            list.add(toUserConversation(doc.getData()));
         }

         list.sort(
            Comparator.comparingLong(UserConversation::getLastMessageTime)
               .reversed()
               .thenComparing(Comparator.comparingLong(UserConversation::getUpdatedAt).reversed())
         );
         return list;
      } catch (ExecutionException | InterruptedException var6) {
         throw this.error("listByUser", var6);
      }
   }

   @Override
   public UserConversation markRead(String uid, String conversationId, long readSeq) {
      DocumentReference ucRef = this.firestore.collection("user_conversations").document(userConvDocId(uid, conversationId));

      try {
         return this.firestore.<UserConversation>runTransaction(tx -> {
            DocumentSnapshot snap = tx.get(ucRef).get();
            if (snap.exists() && snap.getData() != null) {
               UserConversation uc = toUserConversation(snap.getData());
               long effectiveRead = Math.min(Math.max(uc.getLastReadSeq(), readSeq), uc.getLastSeq());
               uc.setLastReadSeq(effectiveRead);
               int unread = effectiveRead >= uc.getLastSeq() ? 0 : (int)Math.min((long)uc.getUnreadCount(), uc.getLastSeq() - effectiveRead);
               uc.setUnreadCount(unread);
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
         } else {
            throw this.error("markRead", var9);
         }
      }
   }

   static Map<String, Object> toMap(Conversation c) {
      Map<String, Object> map = new HashMap<>();
      map.put("conversationId", c.getConversationId());
      map.put("type", c.getType());
      map.put("participantIds", c.getParticipantIds());
      map.put("lastSeq", c.getLastSeq());
      map.put("lastMessagePreview", c.getLastMessagePreview());
      map.put("lastMessageSenderUid", c.getLastMessageSenderUid());
      map.put("lastMessageTime", c.getLastMessageTime());
      map.put("createdAt", c.getCreatedAt());
      map.put("updatedAt", c.getUpdatedAt());
      return map;
   }

   static Conversation toConversation(Map<String, Object> data) {
      List<String> participants = data.get("participantIds") instanceof List<?> l ? l.stream().map(Object::toString).toList() : List.of();
      return Conversation.builder()
         .conversationId(FirestoreSupport.getString(data, "conversationId"))
         .type(FirestoreSupport.getString(data, "type"))
         .participantIds(participants)
         .lastSeq(FirestoreSupport.getLong(data, "lastSeq", 0L))
         .lastMessagePreview(FirestoreSupport.getString(data, "lastMessagePreview"))
         .lastMessageSenderUid(FirestoreSupport.getString(data, "lastMessageSenderUid"))
         .lastMessageTime(FirestoreSupport.getLong(data, "lastMessageTime", 0L))
         .createdAt(FirestoreSupport.getLong(data, "createdAt", 0L))
         .updatedAt(FirestoreSupport.getLong(data, "updatedAt", 0L))
         .build();
   }

   static Map<String, Object> toUserConvMap(UserConversation uc) {
      Map<String, Object> map = new HashMap<>();
      map.put("uid", uc.getUid());
      map.put("conversationId", uc.getConversationId());
      map.put("peerUid", uc.getPeerUid());
      map.put("type", uc.getType());
      map.put("unreadCount", uc.getUnreadCount());
      map.put("lastReadSeq", uc.getLastReadSeq());
      map.put("lastSeq", uc.getLastSeq());
      map.put("lastMessagePreview", uc.getLastMessagePreview());
      map.put("lastMessageSenderUid", uc.getLastMessageSenderUid());
      map.put("lastMessageTime", uc.getLastMessageTime());
      map.put("updatedAt", uc.getUpdatedAt());
      return map;
   }

   static UserConversation toUserConversation(Map<String, Object> data) {
      return UserConversation.builder()
         .uid(FirestoreSupport.getString(data, "uid"))
         .conversationId(FirestoreSupport.getString(data, "conversationId"))
         .peerUid(FirestoreSupport.getString(data, "peerUid"))
         .type(FirestoreSupport.getString(data, "type"))
         .unreadCount(FirestoreSupport.getInt(data, "unreadCount", 0))
         .lastReadSeq(FirestoreSupport.getLong(data, "lastReadSeq", 0L))
         .lastSeq(FirestoreSupport.getLong(data, "lastSeq", 0L))
         .lastMessagePreview(FirestoreSupport.getString(data, "lastMessagePreview"))
         .lastMessageSenderUid(FirestoreSupport.getString(data, "lastMessageSenderUid"))
         .lastMessageTime(FirestoreSupport.getLong(data, "lastMessageTime", 0L))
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
