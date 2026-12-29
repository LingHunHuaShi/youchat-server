package com.zzh.youchatbackend.module.common.entity.vo;

import com.zzh.youchatbackend.common.entity.enums.GenderEnum;
import com.zzh.youchatbackend.common.entity.enums.PrivacyLevelEnum;
import com.zzh.youchatbackend.common.entity.enums.UserStatusEnum;
import com.zzh.youchatbackend.common.entity.po.User;
import java.time.LocalDateTime;

public class UserVO {
   private String uid;
   private String nickName;
   private String email;
   private PrivacyLevelEnum privacyLevel;
   private GenderEnum gender;
   private String introduction;
   private UserStatusEnum status;
   private boolean online;
   private String areaName;
   private String areaCode;
   private LocalDateTime lastLoginTime;
   private Long lastLogoutTime;

   public static UserVO of(User user) {
      return of(user, false);
   }

   public static UserVO of(User user, boolean online) {
      return user == null
         ? null
         : builder()
            .uid(user.getUid())
            .nickName(user.getNickName())
            .email(user.getEmail())
            .privacyLevel(user.getPrivacyLevel())
            .gender(user.getGender())
            .introduction(user.getIntroduction())
            .status(online ? UserStatusEnum.ONLINE : (user.getStatus() == UserStatusEnum.BANNED ? UserStatusEnum.BANNED : UserStatusEnum.OFFLINE))
            .online(online)
            .areaName(user.getAreaName())
            .areaCode(user.getAreaCode())
            .lastLoginTime(user.getLastLoginTime())
            .lastLogoutTime(user.getLastLogoutTime())
            .build();
   }

   public static UserVO.UserVOBuilder builder() {
      return new UserVO.UserVOBuilder();
   }

   public String getUid() {
      return this.uid;
   }

   public String getNickName() {
      return this.nickName;
   }

   public String getEmail() {
      return this.email;
   }

   public PrivacyLevelEnum getPrivacyLevel() {
      return this.privacyLevel;
   }

   public GenderEnum getGender() {
      return this.gender;
   }

   public String getIntroduction() {
      return this.introduction;
   }

   public UserStatusEnum getStatus() {
      return this.status;
   }

   public boolean isOnline() {
      return this.online;
   }

   public String getAreaName() {
      return this.areaName;
   }

   public String getAreaCode() {
      return this.areaCode;
   }

   public LocalDateTime getLastLoginTime() {
      return this.lastLoginTime;
   }

   public Long getLastLogoutTime() {
      return this.lastLogoutTime;
   }

   public void setUid(final String uid) {
      this.uid = uid;
   }

   public void setNickName(final String nickName) {
      this.nickName = nickName;
   }

   public void setEmail(final String email) {
      this.email = email;
   }

   public void setPrivacyLevel(final PrivacyLevelEnum privacyLevel) {
      this.privacyLevel = privacyLevel;
   }

   public void setGender(final GenderEnum gender) {
      this.gender = gender;
   }

   public void setIntroduction(final String introduction) {
      this.introduction = introduction;
   }

   public void setStatus(final UserStatusEnum status) {
      this.status = status;
   }

   public void setOnline(final boolean online) {
      this.online = online;
   }

   public void setAreaName(final String areaName) {
      this.areaName = areaName;
   }

   public void setAreaCode(final String areaCode) {
      this.areaCode = areaCode;
   }

   public void setLastLoginTime(final LocalDateTime lastLoginTime) {
      this.lastLoginTime = lastLoginTime;
   }

   public void setLastLogoutTime(final Long lastLogoutTime) {
      this.lastLogoutTime = lastLogoutTime;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof UserVO other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (this.isOnline() != other.isOnline()) {
         return false;
      } else {
         Object this$lastLogoutTime = this.getLastLogoutTime();
         Object other$lastLogoutTime = other.getLastLogoutTime();
         if (this$lastLogoutTime == null ? other$lastLogoutTime == null : this$lastLogoutTime.equals(other$lastLogoutTime)) {
            Object this$uid = this.getUid();
            Object other$uid = other.getUid();
            if (this$uid == null ? other$uid == null : this$uid.equals(other$uid)) {
               Object this$nickName = this.getNickName();
               Object other$nickName = other.getNickName();
               if (this$nickName == null ? other$nickName == null : this$nickName.equals(other$nickName)) {
                  Object this$email = this.getEmail();
                  Object other$email = other.getEmail();
                  if (this$email == null ? other$email == null : this$email.equals(other$email)) {
                     Object this$privacyLevel = this.getPrivacyLevel();
                     Object other$privacyLevel = other.getPrivacyLevel();
                     if (this$privacyLevel == null ? other$privacyLevel == null : this$privacyLevel.equals(other$privacyLevel)) {
                        Object this$gender = this.getGender();
                        Object other$gender = other.getGender();
                        if (this$gender == null ? other$gender == null : this$gender.equals(other$gender)) {
                           Object this$introduction = this.getIntroduction();
                           Object other$introduction = other.getIntroduction();
                           if (this$introduction == null ? other$introduction == null : this$introduction.equals(other$introduction)) {
                              Object this$status = this.getStatus();
                              Object other$status = other.getStatus();
                              if (this$status == null ? other$status == null : this$status.equals(other$status)) {
                                 Object this$areaName = this.getAreaName();
                                 Object other$areaName = other.getAreaName();
                                 if (this$areaName == null ? other$areaName == null : this$areaName.equals(other$areaName)) {
                                    Object this$areaCode = this.getAreaCode();
                                    Object other$areaCode = other.getAreaCode();
                                    if (this$areaCode == null ? other$areaCode == null : this$areaCode.equals(other$areaCode)) {
                                       Object this$lastLoginTime = this.getLastLoginTime();
                                       Object other$lastLoginTime = other.getLastLoginTime();
                                       return this$lastLoginTime == null ? other$lastLoginTime == null : this$lastLoginTime.equals(other$lastLoginTime);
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
      return other instanceof UserVO;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + (this.isOnline() ? 79 : 97);
      Object $lastLogoutTime = this.getLastLogoutTime();
      result = result * 59 + ($lastLogoutTime == null ? 43 : $lastLogoutTime.hashCode());
      Object $uid = this.getUid();
      result = result * 59 + ($uid == null ? 43 : $uid.hashCode());
      Object $nickName = this.getNickName();
      result = result * 59 + ($nickName == null ? 43 : $nickName.hashCode());
      Object $email = this.getEmail();
      result = result * 59 + ($email == null ? 43 : $email.hashCode());
      Object $privacyLevel = this.getPrivacyLevel();
      result = result * 59 + ($privacyLevel == null ? 43 : $privacyLevel.hashCode());
      Object $gender = this.getGender();
      result = result * 59 + ($gender == null ? 43 : $gender.hashCode());
      Object $introduction = this.getIntroduction();
      result = result * 59 + ($introduction == null ? 43 : $introduction.hashCode());
      Object $status = this.getStatus();
      result = result * 59 + ($status == null ? 43 : $status.hashCode());
      Object $areaName = this.getAreaName();
      result = result * 59 + ($areaName == null ? 43 : $areaName.hashCode());
      Object $areaCode = this.getAreaCode();
      result = result * 59 + ($areaCode == null ? 43 : $areaCode.hashCode());
      Object $lastLoginTime = this.getLastLoginTime();
      return result * 59 + ($lastLoginTime == null ? 43 : $lastLoginTime.hashCode());
   }

   @Override
   public String toString() {
      return "UserVO(uid="
         + this.getUid()
         + ", nickName="
         + this.getNickName()
         + ", email="
         + this.getEmail()
         + ", privacyLevel="
         + this.getPrivacyLevel()
         + ", gender="
         + this.getGender()
         + ", introduction="
         + this.getIntroduction()
         + ", status="
         + this.getStatus()
         + ", online="
         + this.isOnline()
         + ", areaName="
         + this.getAreaName()
         + ", areaCode="
         + this.getAreaCode()
         + ", lastLoginTime="
         + this.getLastLoginTime()
         + ", lastLogoutTime="
         + this.getLastLogoutTime()
         + ")";
   }

   public UserVO() {
   }

   public UserVO(
      final String uid,
      final String nickName,
      final String email,
      final PrivacyLevelEnum privacyLevel,
      final GenderEnum gender,
      final String introduction,
      final UserStatusEnum status,
      final boolean online,
      final String areaName,
      final String areaCode,
      final LocalDateTime lastLoginTime,
      final Long lastLogoutTime
   ) {
      this.uid = uid;
      this.nickName = nickName;
      this.email = email;
      this.privacyLevel = privacyLevel;
      this.gender = gender;
      this.introduction = introduction;
      this.status = status;
      this.online = online;
      this.areaName = areaName;
      this.areaCode = areaCode;
      this.lastLoginTime = lastLoginTime;
      this.lastLogoutTime = lastLogoutTime;
   }

   public static class UserVOBuilder {
      private String uid;
      private String nickName;
      private String email;
      private PrivacyLevelEnum privacyLevel;
      private GenderEnum gender;
      private String introduction;
      private UserStatusEnum status;
      private boolean online;
      private String areaName;
      private String areaCode;
      private LocalDateTime lastLoginTime;
      private Long lastLogoutTime;

      UserVOBuilder() {
      }

      public UserVO.UserVOBuilder uid(final String uid) {
         this.uid = uid;
         return this;
      }

      public UserVO.UserVOBuilder nickName(final String nickName) {
         this.nickName = nickName;
         return this;
      }

      public UserVO.UserVOBuilder email(final String email) {
         this.email = email;
         return this;
      }

      public UserVO.UserVOBuilder privacyLevel(final PrivacyLevelEnum privacyLevel) {
         this.privacyLevel = privacyLevel;
         return this;
      }

      public UserVO.UserVOBuilder gender(final GenderEnum gender) {
         this.gender = gender;
         return this;
      }

      public UserVO.UserVOBuilder introduction(final String introduction) {
         this.introduction = introduction;
         return this;
      }

      public UserVO.UserVOBuilder status(final UserStatusEnum status) {
         this.status = status;
         return this;
      }

      public UserVO.UserVOBuilder online(final boolean online) {
         this.online = online;
         return this;
      }

      public UserVO.UserVOBuilder areaName(final String areaName) {
         this.areaName = areaName;
         return this;
      }

      public UserVO.UserVOBuilder areaCode(final String areaCode) {
         this.areaCode = areaCode;
         return this;
      }

      public UserVO.UserVOBuilder lastLoginTime(final LocalDateTime lastLoginTime) {
         this.lastLoginTime = lastLoginTime;
         return this;
      }

      public UserVO.UserVOBuilder lastLogoutTime(final Long lastLogoutTime) {
         this.lastLogoutTime = lastLogoutTime;
         return this;
      }

      public UserVO build() {
         return new UserVO(
            this.uid,
            this.nickName,
            this.email,
            this.privacyLevel,
            this.gender,
            this.introduction,
            this.status,
            this.online,
            this.areaName,
            this.areaCode,
            this.lastLoginTime,
            this.lastLogoutTime
         );
      }

      @Override
      public String toString() {
         return "UserVO.UserVOBuilder(uid="
            + this.uid
            + ", nickName="
            + this.nickName
            + ", email="
            + this.email
            + ", privacyLevel="
            + this.privacyLevel
            + ", gender="
            + this.gender
            + ", introduction="
            + this.introduction
            + ", status="
            + this.status
            + ", online="
            + this.online
            + ", areaName="
            + this.areaName
            + ", areaCode="
            + this.areaCode
            + ", lastLoginTime="
            + this.lastLoginTime
            + ", lastLogoutTime="
            + this.lastLogoutTime
            + ")";
      }
   }
}
