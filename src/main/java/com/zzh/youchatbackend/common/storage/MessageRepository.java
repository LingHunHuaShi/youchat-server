package com.zzh.youchatbackend.common.storage;

import com.zzh.youchatbackend.module.chat.entity.po.ChatMessage;
import java.util.List;

public interface MessageRepository {
   AppendMessageResult appendDirectMessageAtomic(
      String conversationId, String senderUid, String receiverUid, String clientMsgId, String msgType, String content, long nowMs
   );

   List<ChatMessage> listAfterSeq(String conversationId, long afterSeq, int limit);

   List<ChatMessage> listBeforeSeq(String conversationId, Long beforeSeq, int limit);
}
