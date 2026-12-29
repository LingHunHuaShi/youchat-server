package com.zzh.youchatbackend.module.chat.entity.po;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Conversation {
   private String conversationId;
   /** DIRECT | GROUP */
   private String type;
   private String groupId;
   private List<String> participantIds;
   private long lastSeq;
   private String lastMessagePreview;
   private String lastMessageSenderUid;
   private long lastMessageTime;
   private boolean dissolved;
   private long createdAt;
   private long updatedAt;

   public static String directConversationId(String uidA, String uidB) {
      return uidA.compareTo(uidB) <= 0 ? "direct_" + uidA + "_" + uidB : "direct_" + uidB + "_" + uidA;
   }

   public static String groupConversationId(String gid) {
      return "group_" + gid;
   }
}
