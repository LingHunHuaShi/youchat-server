package com.zzh.youchatbackend.module.chat.entity.vo;

import com.zzh.youchatbackend.common.entity.enums.GroupStatsEnum;
import com.zzh.youchatbackend.common.entity.enums.PrivacyLevelEnum;
import com.zzh.youchatbackend.module.chat.entity.enums.GroupMemberRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupDetailVO {
   private String gid;
   private String conversationId;
   private String groupName;
   private String groupNotice;
   private String ownerUid;
   private String avatarUrl;
   private PrivacyLevelEnum privacyLevel;
   private GroupStatsEnum groupStats;
   private boolean joinApprovalRequired;
   private int maxMembers;
   private int memberCount;
   private GroupMemberRole myRole;
   private long createdAt;
   private long updatedAt;
}
