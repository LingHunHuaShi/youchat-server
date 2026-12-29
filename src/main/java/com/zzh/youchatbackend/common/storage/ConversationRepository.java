package com.zzh.youchatbackend.common.storage;

import com.zzh.youchatbackend.module.chat.entity.po.Conversation;
import com.zzh.youchatbackend.module.chat.entity.po.UserConversation;
import java.util.List;
import java.util.Optional;

public interface ConversationRepository {
   Optional<Conversation> findById(String conversationId);

   Conversation getOrCreateDirect(String uidA, String uidB);

   List<UserConversation> listByUser(String uid);

   UserConversation markRead(String uid, String conversationId, long readSeq);
}
