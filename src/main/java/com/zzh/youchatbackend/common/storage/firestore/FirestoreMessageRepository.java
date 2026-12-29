package com.zzh.youchatbackend.common.storage.firestore;

import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.Query.Direction;
import com.google.cloud.firestore.WriteBatch;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.AppendMessageResult;
import com.zzh.youchatbackend.common.storage.MessageRepository;
import com.zzh.youchatbackend.module.chat.entity.po.ChatMessage;
import com.zzh.youchatbackend.module.chat.entity.po.Conversation;
import com.zzh.youchatbackend.module.chat.entity.po.UserConversation;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = {"youchat.storage.type"}, havingValue = "firestore", matchIfMissing = true)
public class FirestoreMessageRepository implements MessageRepository {
   static final String MESSAGES_SUBCOL = "messages";
   static final String DEDUP_SUBCOL = "dedup";
   private static final int MAX_TX_PARTICIPANTS = 50;
   private final Firestore firestore;

   public FirestoreMessageRepository(Firestore firestore) {
      this.firestore = firestore;
   }

   @Override
   public AppendMessageResult appendMessageAtomic(
      ChatMessage draft, List<String> participantUids, String preview, List<String> mentionedUids, long nowMs
   ) {
      String conversationId = draft.getConversationId();
      String senderUid = draft.getSenderUid();
      String clientMsgId = draft.getClientMsgId();
      Set<String> uniqueParticipants = new LinkedHashSet<>();
      if (participantUids != null) {
         uniqueParticipants.addAll(participantUids);
      }
      if (senderUid != null && !senderUid.isBlank()) {
         uniqueParticipants.add(senderUid);
      }
      List<String> allParticipants = new ArrayList<>(uniqueParticipants);
      boolean updateAllInTx = allParticipants.size() <= MAX_TX_PARTICIPANTS;
      Set<String> mentionSet = new HashSet<>(mentionedUids == null ? List.of() : mentionedUids);
      boolean mentionAll = mentionSet.contains("ALL");

      DocumentReference convRef = this.firestore.collection(FirestoreConversationRepository.CONV_COLLECTION).document(conversationId);
      DocumentReference dedupRef = convRef.collection(DEDUP_SUBCOL).document(FirestoreSupport.safeDocId(senderUid + "_" + clientMsgId));

      try {
         AppendMessageResult txResult = this.firestore.<AppendMessageResult>runTransaction(tx -> {
            // ALL reads MUST happen before any writes in Firestore transactions.
            DocumentSnapshot dedupSnap = tx.get(dedupRef).get();
            if (dedupSnap.exists() && dedupSnap.getData() != null) {
               long existingSeq = FirestoreSupport.getLong(dedupSnap.getData(), "seq", -1L);
               DocumentSnapshot msgSnap = tx.get(convRef.collection(MESSAGES_SUBCOL).document(FirestoreSupport.seqDocId(existingSeq))).get();
               if (msgSnap.exists() && msgSnap.getData() != null) {
                  return new AppendMessageResult(this.toMessage(msgSnap.getData()), true);
               }
            }

            DocumentSnapshot convSnap = tx.get(convRef).get();
            Map<String, DocumentSnapshot> ucSnaps = new HashMap<>();
            if (updateAllInTx) {
               for (String uid : allParticipants) {
                  DocumentReference ucRef = this.firestore.collection(FirestoreConversationRepository.USER_CONV_COLLECTION)
                     .document(FirestoreConversationRepository.userConvDocId(uid, conversationId));
                  ucSnaps.put(uid, tx.get(ucRef).get());
               }
            }

            Conversation conv;
            if (convSnap.exists() && convSnap.getData() != null) {
               conv = FirestoreConversationRepository.toConversation(convSnap.getData());
            } else {
               boolean isGroup = conversationId.startsWith("group_");
               List<String> sorted = new ArrayList<>(allParticipants);
               Collections.sort(sorted);
               conv = Conversation.builder()
                  .conversationId(conversationId)
                  .type(isGroup ? "GROUP" : "DIRECT")
                  .groupId(isGroup ? conversationId.substring(6) : null)
                  .participantIds(sorted)
                  .lastSeq(0L)
                  .createdAt(nowMs)
                  .updatedAt(nowMs)
                  .build();
            }

            long nextSeq = conv.getLastSeq() + 1L;
            String msgId = (draft.getMsgId() != null && !draft.getMsgId().isBlank()) ? draft.getMsgId() : UUID.randomUUID().toString();
            String safePreview = preview == null ? "" : (preview.length() <= 80 ? preview : preview.substring(0, 80));

            ChatMessage message = ChatMessage.builder()
               .msgId(msgId)
               .conversationId(conversationId)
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

            conv.setLastSeq(nextSeq);
            conv.setLastMessagePreview(safePreview);
            conv.setLastMessageSenderUid(senderUid);
            conv.setLastMessageTime(nowMs);
            conv.setUpdatedAt(nowMs);

            DocumentReference msgRef = convRef.collection(MESSAGES_SUBCOL).document(FirestoreSupport.seqDocId(nextSeq));
            tx.set(msgRef, this.toMap(message));
            tx.set(dedupRef, Map.of("msgId", msgId, "seq", nextSeq, "createdAt", nowMs));
            tx.set(convRef, FirestoreConversationRepository.toMap(conv));

            if (updateAllInTx) {
               boolean isSystem = "SYSTEM".equalsIgnoreCase(draft.getMsgType());
               for (String uid : allParticipants) {
                  DocumentSnapshot ucSnap = ucSnaps.get(uid);
                  UserConversation uc;
                  if (ucSnap != null && ucSnap.exists() && ucSnap.getData() != null) {
                     uc = FirestoreConversationRepository.toUserConversation(ucSnap.getData());
                  } else {
                     uc = buildDefaultUserConv(uid, conv, draft.getReceiverUid(), senderUid);
                  }
                  applyMessageToUserConv(uc, nextSeq, safePreview, senderUid, nowMs, isSystem, mentionAll || mentionSet.contains(uid));
                  DocumentReference ucRef = this.firestore.collection(FirestoreConversationRepository.USER_CONV_COLLECTION)
                     .document(FirestoreConversationRepository.userConvDocId(uid, conversationId));
                  tx.set(ucRef, FirestoreConversationRepository.toUserConvMap(uc));
               }
            }
            return new AppendMessageResult(message, false);
         }).get();

         if (!txResult.deduplicated() && !updateAllInTx) {
            ChatMessage msg = txResult.message();
            String safePreview = preview == null ? "" : (preview.length() <= 80 ? preview : preview.substring(0, 80));
            boolean isSystem = "SYSTEM".equalsIgnoreCase(draft.getMsgType());
            boolean isGroup = conversationId.startsWith("group_");
            String gid = isGroup ? conversationId.substring(6) : null;
            for (int i = 0; i < allParticipants.size(); i += 400) {
               WriteBatch batch = this.firestore.batch();
               int end = Math.min(i + 400, allParticipants.size());
               for (int j = i; j < end; j++) {
                  String uid = allParticipants.get(j);
                  DocumentReference ucRef = this.firestore.collection(FirestoreConversationRepository.USER_CONV_COLLECTION)
                     .document(FirestoreConversationRepository.userConvDocId(uid, conversationId));
                  DocumentSnapshot snap = ucRef.get().get();
                  UserConversation uc = snap.exists() && snap.getData() != null
                     ? FirestoreConversationRepository.toUserConversation(snap.getData())
                     : UserConversation.builder().uid(uid).conversationId(conversationId).groupId(gid).type(isGroup ? "GROUP" : "DIRECT").build();
                  applyMessageToUserConv(uc, msg.getSeq(), safePreview, senderUid, nowMs, isSystem, mentionAll || mentionSet.contains(uid));
                  batch.set(ucRef, FirestoreConversationRepository.toUserConvMap(uc));
               }
               batch.commit().get();
            }
         }

         return txResult;
      } catch (ExecutionException | InterruptedException var14) {
         throw this.error("appendMessageAtomic", var14);
      }
   }

   private static UserConversation buildDefaultUserConv(String uid, Conversation conv, String receiverUid, String senderUid) {
      String peerUid = null;
      if ("DIRECT".equals(conv.getType())) {
         peerUid = uid.equals(senderUid) ? receiverUid : senderUid;
      }
      return UserConversation.builder()
         .uid(uid)
         .conversationId(conv.getConversationId())
         .peerUid(peerUid)
         .groupId(conv.getGroupId())
         .type(conv.getType())
         .build();
   }

   private static void applyMessageToUserConv(
      UserConversation uc, long seq, String preview, String senderUid, long nowMs, boolean isSystem, boolean isMentioned
   ) {
      uc.setLastSeq(seq);
      uc.setLastMessagePreview(preview);
      uc.setLastMessageSenderUid(senderUid);
      uc.setLastMessageTime(nowMs);
      uc.setHidden(false);
      uc.setUpdatedAt(nowMs);
      if (uc.getUid().equals(senderUid)) {
         uc.setLastReadSeq(seq);
         uc.setUnreadCount(0);
         uc.setMentionCount(0);
      } else if (!isSystem) {
         uc.setUnreadCount(uc.getUnreadCount() + 1);
         if (isMentioned) {
            uc.setMentionCount(uc.getMentionCount() + 1);
         }
      }
   }

   @Override
   public Optional<ChatMessage> findByMsgId(String conversationId, String msgId) {
      if (msgId == null || msgId.isBlank()) {
         return Optional.empty();
      }
      try {
         List<QueryDocumentSnapshot> docs = this.firestore.collection(FirestoreConversationRepository.CONV_COLLECTION)
            .document(conversationId)
            .collection(MESSAGES_SUBCOL)
            .whereEqualTo("msgId", msgId)
            .limit(1)
            .get()
            .get()
            .getDocuments();
         return docs.isEmpty() ? Optional.empty() : Optional.of(this.toMessage(docs.get(0).getData()));
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("findByMsgId", e);
      }
   }

   @Override
   public List<ChatMessage> findByMsgIds(String conversationId, List<String> msgIds) {
      List<ChatMessage> result = new ArrayList<>();
      if (msgIds == null || msgIds.isEmpty()) {
         return result;
      }
      for (String id : msgIds) {
         this.findByMsgId(conversationId, id).ifPresent(result::add);
      }
      result.sort((a, b) -> Long.compare(a.getSeq(), b.getSeq()));
      return result;
   }

   @Override
   public ChatMessage markRecalled(String conversationId, String msgId, String recalledByUid, String recalledPreview, long recalledAt) {
      ChatMessage target = this.findByMsgId(conversationId, msgId)
         .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Message not found"));
      DocumentReference convRef = this.firestore.collection(FirestoreConversationRepository.CONV_COLLECTION).document(conversationId);
      DocumentReference msgRef = convRef.collection(MESSAGES_SUBCOL).document(FirestoreSupport.seqDocId(target.getSeq()));
      try {
         ChatMessage updated = this.firestore.<ChatMessage>runTransaction(tx -> {
            DocumentSnapshot msgSnap = tx.get(msgRef).get();
            DocumentSnapshot convSnap = tx.get(convRef).get();
            if (!msgSnap.exists() || msgSnap.getData() == null) {
               throw new BusinessException(HttpStatus.NOT_FOUND, "Message not found");
            }
            ChatMessage m = this.toMessage(msgSnap.getData());
            m.setRecalled(true);
            m.setRecalledAt(recalledAt);
            m.setRecalledByUid(recalledByUid);
            m.setContent(recalledPreview);
            m.setMediaUrl(null);
            m.setThumbnailUrl(null);
            m.setForwardItemsJson(null);
            tx.set(msgRef, this.toMap(m));

            if (convSnap.exists() && convSnap.getData() != null) {
               Conversation conv = FirestoreConversationRepository.toConversation(convSnap.getData());
               if (conv.getLastSeq() == m.getSeq()) {
                  conv.setLastMessagePreview(recalledPreview);
                  conv.setUpdatedAt(recalledAt);
                  tx.set(convRef, FirestoreConversationRepository.toMap(conv));
               }
            }
            return m;
         }).get();

         // Update user_conversation previews if this was the latest message
         List<QueryDocumentSnapshot> ucDocs = this.firestore.collection(FirestoreConversationRepository.USER_CONV_COLLECTION)
            .whereEqualTo("conversationId", conversationId).get().get().getDocuments();
         for (int i = 0; i < ucDocs.size(); i += 400) {
            WriteBatch batch = this.firestore.batch();
            boolean hasUpdates = false;
            int end = Math.min(i + 400, ucDocs.size());
            for (int j = i; j < end; j++) {
               UserConversation uc = FirestoreConversationRepository.toUserConversation(ucDocs.get(j).getData());
               if (uc.getLastSeq() == updated.getSeq()) {
                  uc.setLastMessagePreview(recalledPreview);
                  uc.setUpdatedAt(recalledAt);
                  batch.set(ucDocs.get(j).getReference(), FirestoreConversationRepository.toUserConvMap(uc));
                  hasUpdates = true;
               }
            }
            if (hasUpdates) {
               batch.commit().get();
            }
         }
         return updated;
      } catch (ExecutionException | InterruptedException e) {
         if (e.getCause() instanceof BusinessException be) {
            throw be;
         }
         throw this.error("markRecalled", e);
      }
   }

   @Override
   public List<ChatMessage> listAfterSeq(String conversationId, long afterSeq, long minExclusiveSeq, int limit) {
      long effectiveAfter = Math.max(afterSeq, minExclusiveSeq);
      try {
         List<QueryDocumentSnapshot> docs = this.firestore
            .collection(FirestoreConversationRepository.CONV_COLLECTION)
            .document(conversationId)
            .collection(MESSAGES_SUBCOL)
            .whereGreaterThan("seq", effectiveAfter)
            .orderBy("seq", Direction.ASCENDING)
            .limit(limit)
            .get()
            .get()
            .getDocuments();
         List<ChatMessage> list = new ArrayList<>(docs.size());
         for (QueryDocumentSnapshot doc : docs) {
            list.add(this.toMessage(doc.getData()));
         }
         return list;
      } catch (ExecutionException | InterruptedException var9) {
         throw this.error("listAfterSeq", var9);
      }
   }

   @Override
   public List<ChatMessage> listBeforeSeq(String conversationId, Long beforeSeq, long minExclusiveSeq, int limit) {
      try {
         CollectionReference col = this.firestore.collection(FirestoreConversationRepository.CONV_COLLECTION)
            .document(conversationId)
            .collection(MESSAGES_SUBCOL);
         Query query;
         if (beforeSeq == null) {
            query = minExclusiveSeq > 0L
               ? col.whereGreaterThan("seq", minExclusiveSeq).orderBy("seq", Direction.DESCENDING).limit(limit)
               : col.orderBy("seq", Direction.DESCENDING).limit(limit);
         } else {
            query = minExclusiveSeq > 0L
               ? col.whereGreaterThan("seq", minExclusiveSeq).whereLessThan("seq", beforeSeq).orderBy("seq", Direction.DESCENDING).limit(limit)
               : col.whereLessThan("seq", beforeSeq).orderBy("seq", Direction.DESCENDING).limit(limit);
         }
         List<QueryDocumentSnapshot> docs = query.get().get().getDocuments();
         List<ChatMessage> list = new ArrayList<>(docs.size());
         for (QueryDocumentSnapshot doc : docs) {
            list.add(this.toMessage(doc.getData()));
         }
         Collections.reverse(list);
         return list;
      } catch (ExecutionException | InterruptedException var10) {
         throw this.error("listBeforeSeq", var10);
      }
   }

   private Map<String, Object> toMap(ChatMessage m) {
      Map<String, Object> map = new HashMap<>();
      map.put("msgId", m.getMsgId());
      map.put("conversationId", m.getConversationId());
      map.put("seq", m.getSeq());
      map.put("clientMsgId", m.getClientMsgId());
      map.put("senderUid", m.getSenderUid());
      map.put("receiverUid", m.getReceiverUid());
      map.put("msgType", m.getMsgType());
      map.put("content", m.getContent());
      map.put("createdAt", m.getCreatedAt());
      map.put("mediaId", m.getMediaId());
      map.put("mediaUrl", m.getMediaUrl());
      map.put("thumbnailUrl", m.getThumbnailUrl());
      map.put("fileName", m.getFileName());
      map.put("mimeType", m.getMimeType());
      map.put("fileSize", m.getFileSize());
      map.put("mediaWidth", m.getMediaWidth());
      map.put("mediaHeight", m.getMediaHeight());
      map.put("mediaDurationMs", m.getMediaDurationMs());
      map.put("replyToMsgId", m.getReplyToMsgId());
      map.put("replyToSeq", m.getReplyToSeq());
      map.put("replyToSenderUid", m.getReplyToSenderUid());
      map.put("replyToSenderName", m.getReplyToSenderName());
      map.put("replyToPreview", m.getReplyToPreview());
      map.put("mentionedUids", m.getMentionedUids());
      map.put("recalled", m.isRecalled());
      map.put("recalledAt", m.getRecalledAt());
      map.put("recalledByUid", m.getRecalledByUid());
      map.put("forwardTitle", m.getForwardTitle());
      map.put("forwardItemsJson", m.getForwardItemsJson());
      return map;
   }

   private ChatMessage toMessage(Map<String, Object> data) {
      List<String> mentions = data.get("mentionedUids") instanceof List<?> l ? l.stream().map(Object::toString).toList() : null;
      return ChatMessage.builder()
         .msgId(FirestoreSupport.getString(data, "msgId"))
         .conversationId(FirestoreSupport.getString(data, "conversationId"))
         .seq(FirestoreSupport.getLong(data, "seq", 0L))
         .clientMsgId(FirestoreSupport.getString(data, "clientMsgId"))
         .senderUid(FirestoreSupport.getString(data, "senderUid"))
         .receiverUid(FirestoreSupport.getString(data, "receiverUid"))
         .msgType(FirestoreSupport.getString(data, "msgType"))
         .content(FirestoreSupport.getString(data, "content"))
         .createdAt(FirestoreSupport.getLong(data, "createdAt", 0L))
         .mediaId(FirestoreSupport.getString(data, "mediaId"))
         .mediaUrl(FirestoreSupport.getString(data, "mediaUrl"))
         .thumbnailUrl(FirestoreSupport.getString(data, "thumbnailUrl"))
         .fileName(FirestoreSupport.getString(data, "fileName"))
         .mimeType(FirestoreSupport.getString(data, "mimeType"))
         .fileSize(data.get("fileSize") instanceof Number n ? n.longValue() : null)
         .mediaWidth(data.get("mediaWidth") instanceof Number n ? n.intValue() : null)
         .mediaHeight(data.get("mediaHeight") instanceof Number n ? n.intValue() : null)
         .mediaDurationMs(data.get("mediaDurationMs") instanceof Number n ? n.longValue() : null)
         .replyToMsgId(FirestoreSupport.getString(data, "replyToMsgId"))
         .replyToSeq(data.get("replyToSeq") instanceof Number n ? n.longValue() : null)
         .replyToSenderUid(FirestoreSupport.getString(data, "replyToSenderUid"))
         .replyToSenderName(FirestoreSupport.getString(data, "replyToSenderName"))
         .replyToPreview(FirestoreSupport.getString(data, "replyToPreview"))
         .mentionedUids(mentions)
         .recalled(FirestoreSupport.getBoolean(data, "recalled", false))
         .recalledAt(data.get("recalledAt") instanceof Number n ? n.longValue() : null)
         .recalledByUid(FirestoreSupport.getString(data, "recalledByUid"))
         .forwardTitle(FirestoreSupport.getString(data, "forwardTitle"))
         .forwardItemsJson(FirestoreSupport.getString(data, "forwardItemsJson"))
         .build();
   }

   private BusinessException error(String op, Exception e) {
      if (e instanceof InterruptedException) {
         Thread.currentThread().interrupt();
      }
      return new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Firestore error during message " + op, e);
   }
}
