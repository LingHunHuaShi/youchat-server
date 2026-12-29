package com.zzh.youchatbackend.module.chat.entity.vo;

import com.zzh.youchatbackend.module.common.entity.vo.UserVO;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationVO {
   private String conversationId;
   private String type;
   private String peerUid;
   private UserVO peer;
   private String peerRemark;
   private String groupId;
   private String groupName;
   private String groupAvatarUrl;
   private int memberCount;
   private boolean dissolved;
   private int unreadCount;
   private long lastReadSeq;
   private long peerLastReadSeq;
   private long lastSeq;
   private String lastMessagePreview;
   private String lastMessageSenderUid;
   private long lastMessageTime;
   private boolean pinned;
   private long pinnedAt;
   private int mentionCount;
   private Map<String, Long> memberReadSeqs;
}
