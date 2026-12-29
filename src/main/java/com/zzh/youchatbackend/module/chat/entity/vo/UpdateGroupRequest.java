package com.zzh.youchatbackend.module.chat.entity.vo;

import com.zzh.youchatbackend.common.entity.enums.PrivacyLevelEnum;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateGroupRequest {
   @Size(min = 1, max = 64, message = "groupName must be 1 to 64 characters")
   private String groupName;
   @Size(max = 500, message = "groupNotice is too long")
   private String groupNotice;
   private PrivacyLevelEnum privacyLevel;
   private Boolean joinApprovalRequired;
   private String avatarMediaId;
   private String avatarUrl;
}
