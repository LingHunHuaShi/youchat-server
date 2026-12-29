package com.zzh.youchatbackend.module.chat.entity.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserConversation {
   private String uid;
   private String conversationId;
   private String peerUid;
   private String groupId;
   /** DIRECT | GROUP */
   private String type;
   private int unreadCount;
   private long lastReadSeq;
   private long lastSeq;
   private String lastMessagePreview;
   private String lastMessageSenderUid;
   private long lastMessageTime;
   private boolean pinned;
   private long pinnedAt;
   private long clearedBeforeSeq;
   private boolean hidden;
   private int mentionCount;
   private long updatedAt;
}
