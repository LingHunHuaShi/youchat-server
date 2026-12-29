package com.zzh.youchatbackend.module.common.entity.vo;

import com.zzh.youchatbackend.common.entity.enums.GenderEnum;
import com.zzh.youchatbackend.common.entity.enums.PrivacyLevelEnum;
import jakarta.validation.constraints.Size;

public class UpdateProfileRequest {
   @Size(
      min = 1,
      max = 32,
      message = "Nickname must be 1 to 32 characters"
   )
   private String nickName;
   private GenderEnum gender;
   private PrivacyLevelEnum privacyLevel;
   @Size(
      max = 200,
      message = "Introduction must be at most 200 characters"
   )
   private String introduction;
   @Size(
      max = 64,
      message = "Area name is too long"
   )
   private String areaName;
   @Size(
      max = 16,
      message = "Area code is too long"
   )
   private String areaCode;

   public String getNickName() {
      return this.nickName;
   }

   public GenderEnum getGender() {
      return this.gender;
   }

   public PrivacyLevelEnum getPrivacyLevel() {
      return this.privacyLevel;
   }

   public String getIntroduction() {
      return this.introduction;
   }

   public String getAreaName() {
      return this.areaName;
   }

   public String getAreaCode() {
      return this.areaCode;
   }

   public void setNickName(final String nickName) {
      this.nickName = nickName;
   }

   public void setGender(final GenderEnum gender) {
      this.gender = gender;
   }

   public void setPrivacyLevel(final PrivacyLevelEnum privacyLevel) {
      this.privacyLevel = privacyLevel;
   }

   public void setIntroduction(final String introduction) {
      this.introduction = introduction;
   }

   public void setAreaName(final String areaName) {
      this.areaName = areaName;
   }

   public void setAreaCode(final String areaCode) {
      this.areaCode = areaCode;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof UpdateProfileRequest other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$nickName = this.getNickName();
         Object other$nickName = other.getNickName();
         if (this$nickName == null ? other$nickName == null : this$nickName.equals(other$nickName)) {
            Object this$gender = this.getGender();
            Object other$gender = other.getGender();
            if (this$gender == null ? other$gender == null : this$gender.equals(other$gender)) {
               Object this$privacyLevel = this.getPrivacyLevel();
               Object other$privacyLevel = other.getPrivacyLevel();
               if (this$privacyLevel == null ? other$privacyLevel == null : this$privacyLevel.equals(other$privacyLevel)) {
                  Object this$introduction = this.getIntroduction();
                  Object other$introduction = other.getIntroduction();
                  if (this$introduction == null ? other$introduction == null : this$introduction.equals(other$introduction)) {
                     Object this$areaName = this.getAreaName();
                     Object other$areaName = other.getAreaName();
                     if (this$areaName == null ? other$areaName == null : this$areaName.equals(other$areaName)) {
                        Object this$areaCode = this.getAreaCode();
                        Object other$areaCode = other.getAreaCode();
                        return this$areaCode == null ? other$areaCode == null : this$areaCode.equals(other$areaCode);
                     } else {
                        return false;
                     }
                  } else {
                     return false;
                  }
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   protected boolean canEqual(final Object other) {
      return other instanceof UpdateProfileRequest;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $nickName = this.getNickName();
      result = result * 59 + ($nickName == null ? 43 : $nickName.hashCode());
      Object $gender = this.getGender();
      result = result * 59 + ($gender == null ? 43 : $gender.hashCode());
      Object $privacyLevel = this.getPrivacyLevel();
      result = result * 59 + ($privacyLevel == null ? 43 : $privacyLevel.hashCode());
      Object $introduction = this.getIntroduction();
      result = result * 59 + ($introduction == null ? 43 : $introduction.hashCode());
      Object $areaName = this.getAreaName();
      result = result * 59 + ($areaName == null ? 43 : $areaName.hashCode());
      Object $areaCode = this.getAreaCode();
      return result * 59 + ($areaCode == null ? 43 : $areaCode.hashCode());
   }

   @Override
   public String toString() {
      return "UpdateProfileRequest(nickName="
         + this.getNickName()
         + ", gender="
         + this.getGender()
         + ", privacyLevel="
         + this.getPrivacyLevel()
         + ", introduction="
         + this.getIntroduction()
         + ", areaName="
         + this.getAreaName()
         + ", areaCode="
         + this.getAreaCode()
         + ")";
   }

   public UpdateProfileRequest() {
   }

   public UpdateProfileRequest(
      final String nickName,
      final GenderEnum gender,
      final PrivacyLevelEnum privacyLevel,
      final String introduction,
      final String areaName,
      final String areaCode
   ) {
      this.nickName = nickName;
      this.gender = gender;
      this.privacyLevel = privacyLevel;
      this.introduction = introduction;
      this.areaName = areaName;
      this.areaCode = areaCode;
   }
}
