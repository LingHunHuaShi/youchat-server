package com.zzh.youchatbackend.common.storage.firestore;

import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.Query.Direction;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.AppendMessageResult;
import com.zzh.youchatbackend.common.storage.MessageRepository;
import com.zzh.youchatbackend.module.chat.entity.po.ChatMessage;
import com.zzh.youchatbackend.module.chat.entity.po.Conversation;
import com.zzh.youchatbackend.module.chat.entity.po.UserConversation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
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
public class FirestoreMessageRepository implements MessageRepository {
   static final String MESSAGES_SUBCOL = "messages";
   static final String DEDUP_SUBCOL = "dedup";
   private final Firestore firestore;

   public FirestoreMessageRepository(Firestore firestore) {
      this.firestore = firestore;
   }

   @Override
   public AppendMessageResult appendDirectMessageAtomic(
      String conversationId, String senderUid, String receiverUid, String clientMsgId, String msgType, String content, long nowMs
   ) {
      DocumentReference convRef = this.firestore.collection("conversations").document(conversationId);
      DocumentReference dedupRef = convRef.collection("dedup").document(FirestoreSupport.safeDocId(senderUid + "_" + clientMsgId));
      DocumentReference senderUcRef = this.firestore
         .collection("user_conversations")
         .document(FirestoreConversationRepository.userConvDocId(senderUid, conversationId));
      DocumentReference receiverUcRef = this.firestore
         .collection("user_conversations")
         .document(FirestoreConversationRepository.userConvDocId(receiverUid, conversationId));

      try {
         return this.firestore
            .<AppendMessageResult>runTransaction(
               tx -> {
                  DocumentSnapshot dedupSnap = tx.get(dedupRef).get();
                  if (dedupSnap.exists() && dedupSnap.getData() != null) {
                     long existingSeq = FirestoreSupport.getLong(dedupSnap.getData(), "seq", -1L);
                     DocumentSnapshot msgSnap = tx.get(convRef.collection("messages").document(FirestoreSupport.seqDocId(existingSeq))).get();
                     if (msgSnap.exists() && msgSnap.getData() != null) {
                        return new AppendMessageResult(this.toMessage(msgSnap.getData()), true);
                     }
                  }

                  DocumentSnapshot convSnap = tx.get(convRef).get();
                  DocumentSnapshot senderUcSnap = tx.get(senderUcRef).get();
                  DocumentSnapshot receiverUcSnap = tx.get(receiverUcRef).get();
                  Conversation conv;
                  if (convSnap.exists() && convSnap.getData() != null) {
                     conv = FirestoreConversationRepository.toConversation(convSnap.getData());
                  } else {
                     List<String> participants = new ArrayList<>(Arrays.asList(senderUid, receiverUid));
                     Collections.sort(participants);
                     conv = Conversation.builder()
                        .conversationId(conversationId)
                        .type("DIRECT")
                        .participantIds(participants)
                        .lastSeq(0L)
                        .createdAt(nowMs)
                        .updatedAt(nowMs)
                        .build();
                  }

                  long nextSeq = conv.getLastSeq() + 1L;
                  String preview = this.previewOf(content);
                  String msgId = UUID.randomUUID().toString();
                  ChatMessage message = ChatMessage.builder()
                     .msgId(msgId)
                     .conversationId(conversationId)
                     .seq(nextSeq)
                     .clientMsgId(clientMsgId)
                     .senderUid(senderUid)
                     .receiverUid(receiverUid)
                     .msgType(msgType)
                     .content(content)
                     .createdAt(nowMs)
                     .build();
                  conv.setLastSeq(nextSeq);
                  conv.setLastMessagePreview(preview);
                  conv.setLastMessageSenderUid(senderUid);
                  conv.setLastMessageTime(nowMs);
                  conv.setUpdatedAt(nowMs);
                  UserConversation senderUc = senderUcSnap.exists() && senderUcSnap.getData() != null
                     ? FirestoreConversationRepository.toUserConversation(senderUcSnap.getData())
                     : UserConversation.builder().uid(senderUid).conversationId(conversationId).peerUid(receiverUid).type("DIRECT").build();
                  senderUc.setLastSeq(nextSeq);
                  senderUc.setLastReadSeq(nextSeq);
                  senderUc.setUnreadCount(0);
                  senderUc.setLastMessagePreview(preview);
                  senderUc.setLastMessageSenderUid(senderUid);
                  senderUc.setLastMessageTime(nowMs);
                  senderUc.setUpdatedAt(nowMs);
                  UserConversation receiverUc = receiverUcSnap.exists() && receiverUcSnap.getData() != null
                     ? FirestoreConversationRepository.toUserConversation(receiverUcSnap.getData())
                     : UserConversation.builder().uid(receiverUid).conversationId(conversationId).peerUid(senderUid).type("DIRECT").build();
                  receiverUc.setLastSeq(nextSeq);
                  receiverUc.setUnreadCount(receiverUc.getUnreadCount() + 1);
                  receiverUc.setLastMessagePreview(preview);
                  receiverUc.setLastMessageSenderUid(senderUid);
                  receiverUc.setLastMessageTime(nowMs);
                  receiverUc.setUpdatedAt(nowMs);
                  DocumentReference msgRef = convRef.collection("messages").document(FirestoreSupport.seqDocId(nextSeq));
                  tx.set(msgRef, this.toMap(message));
                  tx.set(dedupRef, Map.of("msgId", msgId, "seq", nextSeq, "createdAt", nowMs));
                  tx.set(convRef, FirestoreConversationRepository.toMap(conv));
                  tx.set(senderUcRef, FirestoreConversationRepository.toUserConvMap(senderUc));
                  tx.set(receiverUcRef, FirestoreConversationRepository.toUserConvMap(receiverUc));
                  return new AppendMessageResult(message, false);
               }
            )
            .get();
      } catch (ExecutionException | InterruptedException var14) {
         throw this.error("appendDirectMessageAtomic", var14);
      }
   }

   @Override
   public List<ChatMessage> listAfterSeq(String conversationId, long afterSeq, int limit) {
      try {
         List<QueryDocumentSnapshot> docs = this.firestore
            .collection("conversations")
            .document(conversationId)
            .collection("messages")
            .whereGreaterThan("seq", Long.valueOf(afterSeq))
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
   public List<ChatMessage> listBeforeSeq(String conversationId, Long beforeSeq, int limit) {
      try {
         CollectionReference col = this.firestore.collection("conversations").document(conversationId).collection("messages");
         Query query = beforeSeq == null
            ? col.orderBy("seq", Direction.DESCENDING).limit(limit)
            : col.whereLessThan("seq", beforeSeq).orderBy("seq", Direction.DESCENDING).limit(limit);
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

   private String previewOf(String content) {
      if (content == null) {
         return "";
      } else {
         return content.length() <= 60 ? content : content.substring(0, 60);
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
      return map;
   }

   private ChatMessage toMessage(Map<String, Object> data) {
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
         .build();
   }

   private BusinessException error(String op, Exception e) {
      if (e instanceof InterruptedException) {
         Thread.currentThread().interrupt();
      }

      return new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Firestore error during message " + op, e);
   }
}
