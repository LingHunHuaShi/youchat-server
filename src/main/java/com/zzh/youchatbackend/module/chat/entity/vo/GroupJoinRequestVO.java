package com.zzh.youchatbackend.module.chat.entity.vo;

import com.zzh.youchatbackend.module.common.entity.vo.UserVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupJoinRequestVO {
   private String requestId;
   private String gid;
   private String groupName;
   private String groupAvatarUrl;
   private String applicantUid;
   private UserVO applicant;
   private String inviterUid;
   private UserVO inviter;
   private String requestType;
   private String reason;
   private String status;
   private String operatorUid;
   private long createdAt;
   private long handledAt;
}
