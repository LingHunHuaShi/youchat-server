package com.zzh.youchatbackend.module.chat.entity.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupJoinRequest {
   private String requestId;
   private String gid;
   private String applicantUid;
   private String inviterUid;
   /** APPLY | INVITE */
   private String requestType;
   private String reason;
   /** PENDING | APPROVED | REJECTED */
   private String status;
   private String operatorUid;
   private long createdAt;
   private long handledAt;
}
