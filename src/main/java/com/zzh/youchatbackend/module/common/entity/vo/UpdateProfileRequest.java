package com.zzh.youchatbackend.module.common.entity.vo;

import com.zzh.youchatbackend.common.entity.enums.GenderEnum;
import com.zzh.youchatbackend.common.entity.enums.PrivacyLevelEnum;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest {
   @Size(min = 1, max = 32, message = "Nickname must be 1 to 32 characters")
   private String nickName;
   private GenderEnum gender;
   private PrivacyLevelEnum privacyLevel;
   @Size(max = 200, message = "Introduction must be at most 200 characters")
   private String introduction;
   @Size(max = 64, message = "Area name is too long")
   private String areaName;
   @Size(max = 16, message = "Area code is too long")
   private String areaCode;
   @Size(max = 1024, message = "Avatar URL is too long")
   private String avatarUrl;
   @Size(max = 64, message = "Avatar mediaId is too long")
   private String avatarMediaId;
}
