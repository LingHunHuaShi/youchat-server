package com.zzh.youchatbackend.module.chat.entity.vo;

import com.zzh.youchatbackend.module.chat.entity.enums.GroupMemberRole;
import com.zzh.youchatbackend.module.common.entity.vo.UserVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupMemberVO {
   private String gid;
   private String uid;
   private GroupMemberRole role;
   private String nicknameInGroup;
   private String invitedByUid;
   private long joinedAt;
   private UserVO user;
}
