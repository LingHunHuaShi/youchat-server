package com.zzh.youchatbackend.common.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zzh.youchatbackend.common.entity.enums.GenderEnum;
import com.zzh.youchatbackend.common.entity.enums.PrivacyLevelEnum;
import com.zzh.youchatbackend.common.entity.enums.UserStatusEnum;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

@TableName("user")
public class User {
   @TableId(
      value = "uid",
      type = IdType.INPUT
   )
   private String uid;
   @TableField("email")
   private String email;
   @TableField("nick_name")
   private String nickName;
   @TableField("privacy_level")
   private PrivacyLevelEnum privacyLevel;
   @TableField("gender")
   private GenderEnum gender;
   @TableField("password")
   private String password;
   @TableField("introduction")
   private String introduction;
   @TableField("status")
   private UserStatusEnum status;
   @TableField("create_time")
   @JsonFormat(
      pattern = "yyyy-MM-dd HH:mm:ss",
      timezone = "GMT+8"
   )
   @DateTimeFormat(
      pattern = "yyyy-MM-dd HH:mm:ss"
   )
   private LocalDateTime createTime;
   @TableField("last_login_time")
   @JsonFormat(
      pattern = "yyyy-MM-dd HH:mm:ss",
      timezone = "GMT+8"
   )
   @DateTimeFormat(
      pattern = "yyyy-MM-dd HH:mm:ss"
   )
   private LocalDateTime lastLoginTime;
   @TableField("last_logout_time")
   private Long lastLogoutTime;
   @TableField("area_name")
   private String areaName;
   @TableField("area_code")
   private String areaCode;

   public static User.UserBuilder builder() {
      return new User.UserBuilder();
   }

   public String getUid() {
      return this.uid;
   }

   public String getEmail() {
      return this.email;
   }

   public String getNickName() {
      return this.nickName;
   }

   public PrivacyLevelEnum getPrivacyLevel() {
      return this.privacyLevel;
   }

   public GenderEnum getGender() {
      return this.gender;
   }

   public String getPassword() {
      return this.password;
   }

   public String getIntroduction() {
      return this.introduction;
   }

   public UserStatusEnum getStatus() {
      return this.status;
   }

   public LocalDateTime getCreateTime() {
      return this.createTime;
   }

   public LocalDateTime getLastLoginTime() {
      return this.lastLoginTime;
   }

   public Long getLastLogoutTime() {
      return this.lastLogoutTime;
   }

   public String getAreaName() {
      return this.areaName;
   }

   public String getAreaCode() {
      return this.areaCode;
   }

   public void setUid(final String uid) {
      this.uid = uid;
   }

   public void setEmail(final String email) {
      this.email = email;
   }

   public void setNickName(final String nickName) {
      this.nickName = nickName;
   }

   public void setPrivacyLevel(final PrivacyLevelEnum privacyLevel) {
      this.privacyLevel = privacyLevel;
   }

   public void setGender(final GenderEnum gender) {
      this.gender = gender;
   }

   public void setPassword(final String password) {
      this.password = password;
   }

   public void setIntroduction(final String introduction) {
      this.introduction = introduction;
   }

   public void setStatus(final UserStatusEnum status) {
      this.status = status;
   }

   @JsonFormat(
      pattern = "yyyy-MM-dd HH:mm:ss",
      timezone = "GMT+8"
   )
   public void setCreateTime(final LocalDateTime createTime) {
      this.createTime = createTime;
   }

   @JsonFormat(
      pattern = "yyyy-MM-dd HH:mm:ss",
      timezone = "GMT+8"
   )
   public void setLastLoginTime(final LocalDateTime lastLoginTime) {
      this.lastLoginTime = lastLoginTime;
   }

   public void setLastLogoutTime(final Long lastLogoutTime) {
      this.lastLogoutTime = lastLogoutTime;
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
      } else if (!(o instanceof User other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$lastLogoutTime = this.getLastLogoutTime();
         Object other$lastLogoutTime = other.getLastLogoutTime();
         if (this$lastLogoutTime == null ? other$lastLogoutTime == null : this$lastLogoutTime.equals(other$lastLogoutTime)) {
            Object this$uid = this.getUid();
            Object other$uid = other.getUid();
            if (this$uid == null ? other$uid == null : this$uid.equals(other$uid)) {
               Object this$email = this.getEmail();
               Object other$email = other.getEmail();
               if (this$email == null ? other$email == null : this$email.equals(other$email)) {
                  Object this$nickName = this.getNickName();
                  Object other$nickName = other.getNickName();
                  if (this$nickName == null ? other$nickName == null : this$nickName.equals(other$nickName)) {
                     Object this$privacyLevel = this.getPrivacyLevel();
                     Object other$privacyLevel = other.getPrivacyLevel();
                     if (this$privacyLevel == null ? other$privacyLevel == null : this$privacyLevel.equals(other$privacyLevel)) {
                        Object this$gender = this.getGender();
                        Object other$gender = other.getGender();
                        if (this$gender == null ? other$gender == null : this$gender.equals(other$gender)) {
                           Object this$password = this.getPassword();
                           Object other$password = other.getPassword();
                           if (this$password == null ? other$password == null : this$password.equals(other$password)) {
                              Object this$introduction = this.getIntroduction();
                              Object other$introduction = other.getIntroduction();
                              if (this$introduction == null ? other$introduction == null : this$introduction.equals(other$introduction)) {
                                 Object this$status = this.getStatus();
                                 Object other$status = other.getStatus();
                                 if (this$status == null ? other$status == null : this$status.equals(other$status)) {
                                    Object this$createTime = this.getCreateTime();
                                    Object other$createTime = other.getCreateTime();
                                    if (this$createTime == null ? other$createTime == null : this$createTime.equals(other$createTime)) {
                                       Object this$lastLoginTime = this.getLastLoginTime();
                                       Object other$lastLoginTime = other.getLastLoginTime();
                                       if (this$lastLoginTime == null ? other$lastLoginTime == null : this$lastLoginTime.equals(other$lastLoginTime)) {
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
      return other instanceof User;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $lastLogoutTime = this.getLastLogoutTime();
      result = result * 59 + ($lastLogoutTime == null ? 43 : $lastLogoutTime.hashCode());
      Object $uid = this.getUid();
      result = result * 59 + ($uid == null ? 43 : $uid.hashCode());
      Object $email = this.getEmail();
      result = result * 59 + ($email == null ? 43 : $email.hashCode());
      Object $nickName = this.getNickName();
      result = result * 59 + ($nickName == null ? 43 : $nickName.hashCode());
      Object $privacyLevel = this.getPrivacyLevel();
      result = result * 59 + ($privacyLevel == null ? 43 : $privacyLevel.hashCode());
      Object $gender = this.getGender();
      result = result * 59 + ($gender == null ? 43 : $gender.hashCode());
      Object $password = this.getPassword();
      result = result * 59 + ($password == null ? 43 : $password.hashCode());
      Object $introduction = this.getIntroduction();
      result = result * 59 + ($introduction == null ? 43 : $introduction.hashCode());
      Object $status = this.getStatus();
      result = result * 59 + ($status == null ? 43 : $status.hashCode());
      Object $createTime = this.getCreateTime();
      result = result * 59 + ($createTime == null ? 43 : $createTime.hashCode());
      Object $lastLoginTime = this.getLastLoginTime();
      result = result * 59 + ($lastLoginTime == null ? 43 : $lastLoginTime.hashCode());
      Object $areaName = this.getAreaName();
      result = result * 59 + ($areaName == null ? 43 : $areaName.hashCode());
      Object $areaCode = this.getAreaCode();
      return result * 59 + ($areaCode == null ? 43 : $areaCode.hashCode());
   }

   @Override
   public String toString() {
      return "User(uid="
         + this.getUid()
         + ", email="
         + this.getEmail()
         + ", nickName="
         + this.getNickName()
         + ", privacyLevel="
         + this.getPrivacyLevel()
         + ", gender="
         + this.getGender()
         + ", password="
         + this.getPassword()
         + ", introduction="
         + this.getIntroduction()
         + ", status="
         + this.getStatus()
         + ", createTime="
         + this.getCreateTime()
         + ", lastLoginTime="
         + this.getLastLoginTime()
         + ", lastLogoutTime="
         + this.getLastLogoutTime()
         + ", areaName="
         + this.getAreaName()
         + ", areaCode="
         + this.getAreaCode()
         + ")";
   }

   public User() {
   }

   public User(
      final String uid,
      final String email,
      final String nickName,
      final PrivacyLevelEnum privacyLevel,
      final GenderEnum gender,
      final String password,
      final String introduction,
      final UserStatusEnum status,
      final LocalDateTime createTime,
      final LocalDateTime lastLoginTime,
      final Long lastLogoutTime,
      final String areaName,
      final String areaCode
   ) {
      this.uid = uid;
      this.email = email;
      this.nickName = nickName;
      this.privacyLevel = privacyLevel;
      this.gender = gender;
      this.password = password;
      this.introduction = introduction;
      this.status = status;
      this.createTime = createTime;
      this.lastLoginTime = lastLoginTime;
      this.lastLogoutTime = lastLogoutTime;
      this.areaName = areaName;
      this.areaCode = areaCode;
   }

   public static class UserBuilder {
      private String uid;
      private String email;
      private String nickName;
      private PrivacyLevelEnum privacyLevel;
      private GenderEnum gender;
      private String password;
      private String introduction;
      private UserStatusEnum status;
      private LocalDateTime createTime;
      private LocalDateTime lastLoginTime;
      private Long lastLogoutTime;
      private String areaName;
      private String areaCode;

      UserBuilder() {
      }

      public User.UserBuilder uid(final String uid) {
         this.uid = uid;
         return this;
      }

      public User.UserBuilder email(final String email) {
         this.email = email;
         return this;
      }

      public User.UserBuilder nickName(final String nickName) {
         this.nickName = nickName;
         return this;
      }

      public User.UserBuilder privacyLevel(final PrivacyLevelEnum privacyLevel) {
         this.privacyLevel = privacyLevel;
         return this;
      }

      public User.UserBuilder gender(final GenderEnum gender) {
         this.gender = gender;
         return this;
      }

      public User.UserBuilder password(final String password) {
         this.password = password;
         return this;
      }

      public User.UserBuilder introduction(final String introduction) {
         this.introduction = introduction;
         return this;
      }

      public User.UserBuilder status(final UserStatusEnum status) {
         this.status = status;
         return this;
      }

      @JsonFormat(
         pattern = "yyyy-MM-dd HH:mm:ss",
         timezone = "GMT+8"
      )
      public User.UserBuilder createTime(final LocalDateTime createTime) {
         this.createTime = createTime;
         return this;
      }

      @JsonFormat(
         pattern = "yyyy-MM-dd HH:mm:ss",
         timezone = "GMT+8"
      )
      public User.UserBuilder lastLoginTime(final LocalDateTime lastLoginTime) {
         this.lastLoginTime = lastLoginTime;
         return this;
      }

      public User.UserBuilder lastLogoutTime(final Long lastLogoutTime) {
         this.lastLogoutTime = lastLogoutTime;
         return this;
      }

      public User.UserBuilder areaName(final String areaName) {
         this.areaName = areaName;
         return this;
      }

      public User.UserBuilder areaCode(final String areaCode) {
         this.areaCode = areaCode;
         return this;
      }

      public User build() {
         return new User(
            this.uid,
            this.email,
            this.nickName,
            this.privacyLevel,
            this.gender,
            this.password,
            this.introduction,
            this.status,
            this.createTime,
            this.lastLoginTime,
            this.lastLogoutTime,
            this.areaName,
            this.areaCode
         );
      }

      @Override
      public String toString() {
         return "User.UserBuilder(uid="
            + this.uid
            + ", email="
            + this.email
            + ", nickName="
            + this.nickName
            + ", privacyLevel="
            + this.privacyLevel
            + ", gender="
            + this.gender
            + ", password="
            + this.password
            + ", introduction="
            + this.introduction
            + ", status="
            + this.status
            + ", createTime="
            + this.createTime
            + ", lastLoginTime="
            + this.lastLoginTime
            + ", lastLogoutTime="
            + this.lastLogoutTime
            + ", areaName="
            + this.areaName
            + ", areaCode="
            + this.areaCode
            + ")";
      }
   }
}
