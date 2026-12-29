package com.zzh.youchatbackend.common.storage;

import com.zzh.youchatbackend.module.chat.entity.po.ChatMessage;
import java.util.List;
import java.util.Optional;

public interface MessageRepository {
   default AppendMessageResult appendDirectMessageAtomic(
      String conversationId, String senderUid, String receiverUid, String clientMsgId, String msgType, String content, long nowMs
   ) {
      ChatMessage draft = ChatMessage.builder()
         .conversationId(conversationId)
         .senderUid(senderUid)
         .receiverUid(receiverUid)
         .clientMsgId(clientMsgId)
         .msgType(msgType)
         .content(content)
         .createdAt(nowMs)
         .build();
      String preview = content == null ? "" : (content.length() <= 60 ? content : content.substring(0, 60));
      return this.appendMessageAtomic(draft, List.of(senderUid, receiverUid), preview, List.of(), nowMs);
   }

   AppendMessageResult appendMessageAtomic(
      ChatMessage draft, List<String> participantUids, String preview, List<String> mentionedUids, long nowMs
   );

   Optional<ChatMessage> findByMsgId(String conversationId, String msgId);

   List<ChatMessage> findByMsgIds(String conversationId, List<String> msgIds);

   ChatMessage markRecalled(String conversationId, String msgId, String recalledByUid, String recalledPreview, long recalledAt);

   default List<ChatMessage> listAfterSeq(String conversationId, long afterSeq, int limit) {
      return this.listAfterSeq(conversationId, afterSeq, 0L, limit);
   }

   List<ChatMessage> listAfterSeq(String conversationId, long afterSeq, long minExclusiveSeq, int limit);

   default List<ChatMessage> listBeforeSeq(String conversationId, Long beforeSeq, int limit) {
      return this.listBeforeSeq(conversationId, beforeSeq, 0L, limit);
   }

   List<ChatMessage> listBeforeSeq(String conversationId, Long beforeSeq, long minExclusiveSeq, int limit);
}
