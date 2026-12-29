package com.zzh.youchatbackend.common.storage;

import com.zzh.youchatbackend.module.chat.entity.po.Conversation;
import com.zzh.youchatbackend.module.chat.entity.po.UserConversation;
import java.util.List;
import java.util.Optional;

public interface ConversationRepository {
   Optional<Conversation> findById(String conversationId);

   Conversation getOrCreateDirect(String uidA, String uidB);

   Conversation createGroupConversation(String gid, List<String> memberUids, long nowMs);

   void addGroupParticipant(String gid, String uid, long nowMs);

   void removeGroupParticipant(String gid, String uid);

   void markConversationDissolved(String conversationId, long nowMs);

   Optional<UserConversation> findUserConversation(String uid, String conversationId);

   List<UserConversation> listByConversation(String conversationId);

   List<UserConversation> listByUser(String uid);

   UserConversation markRead(String uid, String conversationId, long readSeq);

   UserConversation setPinned(String uid, String conversationId, boolean pinned, long nowMs);

   UserConversation clearHistory(String uid, String conversationId, long nowMs);

   void hideConversation(String uid, String conversationId, boolean clearHistory, long nowMs);

   void unhideConversation(String uid, String conversationId, long nowMs);
}
