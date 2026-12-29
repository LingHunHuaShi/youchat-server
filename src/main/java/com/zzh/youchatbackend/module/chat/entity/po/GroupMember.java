package com.zzh.youchatbackend.module.chat.entity.po;

import com.zzh.youchatbackend.module.chat.entity.enums.GroupMemberRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupMember {
   private String gid;
   private String uid;
   private GroupMemberRole role;
   private String nicknameInGroup;
   private String invitedByUid;
   private long joinedAt;
   private long updatedAt;
}
