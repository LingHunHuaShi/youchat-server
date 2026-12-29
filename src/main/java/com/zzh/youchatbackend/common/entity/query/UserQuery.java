package com.zzh.youchatbackend.common.entity.query;

import com.zzh.youchatbackend.common.entity.enums.GenderEnum;
import com.zzh.youchatbackend.common.entity.enums.PrivacyLevelEnum;
import com.zzh.youchatbackend.common.entity.enums.UserStatusEnum;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class UserQuery {
   private String uid;
   private String uidFuzzy;
   private String email;
   private String emailFuzzy;
   private String nickName;
   private String nickNameFuzzy;
   private PrivacyLevelEnum privacyLevel;
   private GenderEnum gender;
   private UserStatusEnum status;
   @DateTimeFormat(
      pattern = "yyyy-MM-dd"
   )
   private LocalDate createDate;
   @DateTimeFormat(
      pattern = "yyyy-MM-dd"
   )
   private LocalDate lastLoginDate;
   private Long lastLogoutTime;

   UserQuery(
      final String uid,
      final String uidFuzzy,
      final String email,
      final String emailFuzzy,
      final String nickName,
      final String nickNameFuzzy,
      final PrivacyLevelEnum privacyLevel,
      final GenderEnum gender,
      final UserStatusEnum status,
      final LocalDate createDate,
      final LocalDate lastLoginDate,
      final Long lastLogoutTime
   ) {
      this.uid = uid;
      this.uidFuzzy = uidFuzzy;
      this.email = email;
      this.emailFuzzy = emailFuzzy;
      this.nickName = nickName;
      this.nickNameFuzzy = nickNameFuzzy;
      this.privacyLevel = privacyLevel;
      this.gender = gender;
      this.status = status;
      this.createDate = createDate;
      this.lastLoginDate = lastLoginDate;
      this.lastLogoutTime = lastLogoutTime;
   }

   public static UserQuery.UserQueryBuilder builder() {
      return new UserQuery.UserQueryBuilder();
   }

   public String getUid() {
      return this.uid;
   }

   public String getUidFuzzy() {
      return this.uidFuzzy;
   }

   public String getEmail() {
      return this.email;
   }

   public String getEmailFuzzy() {
      return this.emailFuzzy;
   }

   public String getNickName() {
      return this.nickName;
   }

   public String getNickNameFuzzy() {
      return this.nickNameFuzzy;
   }

   public PrivacyLevelEnum getPrivacyLevel() {
      return this.privacyLevel;
   }

   public GenderEnum getGender() {
      return this.gender;
   }

   public UserStatusEnum getStatus() {
      return this.status;
   }

   public LocalDate getCreateDate() {
      return this.createDate;
   }

   public LocalDate getLastLoginDate() {
      return this.lastLoginDate;
   }

   public Long getLastLogoutTime() {
      return this.lastLogoutTime;
   }

   public void setUid(final String uid) {
      this.uid = uid;
   }

   public void setUidFuzzy(final String uidFuzzy) {
      this.uidFuzzy = uidFuzzy;
   }

   public void setEmail(final String email) {
      this.email = email;
   }

   public void setEmailFuzzy(final String emailFuzzy) {
      this.emailFuzzy = emailFuzzy;
   }

   public void setNickName(final String nickName) {
      this.nickName = nickName;
   }

   public void setNickNameFuzzy(final String nickNameFuzzy) {
      this.nickNameFuzzy = nickNameFuzzy;
   }

   public void setPrivacyLevel(final PrivacyLevelEnum privacyLevel) {
      this.privacyLevel = privacyLevel;
   }

   public void setGender(final GenderEnum gender) {
      this.gender = gender;
   }

   public void setStatus(final UserStatusEnum status) {
      this.status = status;
   }

   public void setCreateDate(final LocalDate createDate) {
      this.createDate = createDate;
   }

   public void setLastLoginDate(final LocalDate lastLoginDate) {
      this.lastLoginDate = lastLoginDate;
   }

   public void setLastLogoutTime(final Long lastLogoutTime) {
      this.lastLogoutTime = lastLogoutTime;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof UserQuery other)) {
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
               Object this$uidFuzzy = this.getUidFuzzy();
               Object other$uidFuzzy = other.getUidFuzzy();
               if (this$uidFuzzy == null ? other$uidFuzzy == null : this$uidFuzzy.equals(other$uidFuzzy)) {
                  Object this$email = this.getEmail();
                  Object other$email = other.getEmail();
                  if (this$email == null ? other$email == null : this$email.equals(other$email)) {
                     Object this$emailFuzzy = this.getEmailFuzzy();
                     Object other$emailFuzzy = other.getEmailFuzzy();
                     if (this$emailFuzzy == null ? other$emailFuzzy == null : this$emailFuzzy.equals(other$emailFuzzy)) {
                        Object this$nickName = this.getNickName();
                        Object other$nickName = other.getNickName();
                        if (this$nickName == null ? other$nickName == null : this$nickName.equals(other$nickName)) {
                           Object this$nickNameFuzzy = this.getNickNameFuzzy();
                           Object other$nickNameFuzzy = other.getNickNameFuzzy();
                           if (this$nickNameFuzzy == null ? other$nickNameFuzzy == null : this$nickNameFuzzy.equals(other$nickNameFuzzy)) {
                              Object this$privacyLevel = this.getPrivacyLevel();
                              Object other$privacyLevel = other.getPrivacyLevel();
                              if (this$privacyLevel == null ? other$privacyLevel == null : this$privacyLevel.equals(other$privacyLevel)) {
                                 Object this$gender = this.getGender();
                                 Object other$gender = other.getGender();
                                 if (this$gender == null ? other$gender == null : this$gender.equals(other$gender)) {
                                    Object this$status = this.getStatus();
                                    Object other$status = other.getStatus();
                                    if (this$status == null ? other$status == null : this$status.equals(other$status)) {
                                       Object this$createDate = this.getCreateDate();
                                       Object other$createDate = other.getCreateDate();
                                       if (this$createDate == null ? other$createDate == null : this$createDate.equals(other$createDate)) {
                                          Object this$lastLoginDate = this.getLastLoginDate();
                                          Object other$lastLoginDate = other.getLastLoginDate();
                                          return this$lastLoginDate == null ? other$lastLoginDate == null : this$lastLoginDate.equals(other$lastLoginDate);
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
      return other instanceof UserQuery;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $lastLogoutTime = this.getLastLogoutTime();
      result = result * 59 + ($lastLogoutTime == null ? 43 : $lastLogoutTime.hashCode());
      Object $uid = this.getUid();
      result = result * 59 + ($uid == null ? 43 : $uid.hashCode());
      Object $uidFuzzy = this.getUidFuzzy();
      result = result * 59 + ($uidFuzzy == null ? 43 : $uidFuzzy.hashCode());
      Object $email = this.getEmail();
      result = result * 59 + ($email == null ? 43 : $email.hashCode());
      Object $emailFuzzy = this.getEmailFuzzy();
      result = result * 59 + ($emailFuzzy == null ? 43 : $emailFuzzy.hashCode());
      Object $nickName = this.getNickName();
      result = result * 59 + ($nickName == null ? 43 : $nickName.hashCode());
      Object $nickNameFuzzy = this.getNickNameFuzzy();
      result = result * 59 + ($nickNameFuzzy == null ? 43 : $nickNameFuzzy.hashCode());
      Object $privacyLevel = this.getPrivacyLevel();
      result = result * 59 + ($privacyLevel == null ? 43 : $privacyLevel.hashCode());
      Object $gender = this.getGender();
      result = result * 59 + ($gender == null ? 43 : $gender.hashCode());
      Object $status = this.getStatus();
      result = result * 59 + ($status == null ? 43 : $status.hashCode());
      Object $createDate = this.getCreateDate();
      result = result * 59 + ($createDate == null ? 43 : $createDate.hashCode());
      Object $lastLoginDate = this.getLastLoginDate();
      return result * 59 + ($lastLoginDate == null ? 43 : $lastLoginDate.hashCode());
   }

   @Override
   public String toString() {
      return "UserQuery(uid="
         + this.getUid()
         + ", uidFuzzy="
         + this.getUidFuzzy()
         + ", email="
         + this.getEmail()
         + ", emailFuzzy="
         + this.getEmailFuzzy()
         + ", nickName="
         + this.getNickName()
         + ", nickNameFuzzy="
         + this.getNickNameFuzzy()
         + ", privacyLevel="
         + this.getPrivacyLevel()
         + ", gender="
         + this.getGender()
         + ", status="
         + this.getStatus()
         + ", createDate="
         + this.getCreateDate()
         + ", lastLoginDate="
         + this.getLastLoginDate()
         + ", lastLogoutTime="
         + this.getLastLogoutTime()
         + ")";
   }

   public static class UserQueryBuilder {
      private String uid;
      private String uidFuzzy;
      private String email;
      private String emailFuzzy;
      private String nickName;
      private String nickNameFuzzy;
      private PrivacyLevelEnum privacyLevel;
      private GenderEnum gender;
      private UserStatusEnum status;
      private LocalDate createDate;
      private LocalDate lastLoginDate;
      private Long lastLogoutTime;

      UserQueryBuilder() {
      }

      public UserQuery.UserQueryBuilder uid(final String uid) {
         this.uid = uid;
         return this;
      }

      public UserQuery.UserQueryBuilder uidFuzzy(final String uidFuzzy) {
         this.uidFuzzy = uidFuzzy;
         return this;
      }

      public UserQuery.UserQueryBuilder email(final String email) {
         this.email = email;
         return this;
      }

      public UserQuery.UserQueryBuilder emailFuzzy(final String emailFuzzy) {
         this.emailFuzzy = emailFuzzy;
         return this;
      }

      public UserQuery.UserQueryBuilder nickName(final String nickName) {
         this.nickName = nickName;
         return this;
      }

      public UserQuery.UserQueryBuilder nickNameFuzzy(final String nickNameFuzzy) {
         this.nickNameFuzzy = nickNameFuzzy;
         return this;
      }

      public UserQuery.UserQueryBuilder privacyLevel(final PrivacyLevelEnum privacyLevel) {
         this.privacyLevel = privacyLevel;
         return this;
      }

      public UserQuery.UserQueryBuilder gender(final GenderEnum gender) {
         this.gender = gender;
         return this;
      }

      public UserQuery.UserQueryBuilder status(final UserStatusEnum status) {
         this.status = status;
         return this;
      }

      public UserQuery.UserQueryBuilder createDate(final LocalDate createDate) {
         this.createDate = createDate;
         return this;
      }

      public UserQuery.UserQueryBuilder lastLoginDate(final LocalDate lastLoginDate) {
         this.lastLoginDate = lastLoginDate;
         return this;
      }

      public UserQuery.UserQueryBuilder lastLogoutTime(final Long lastLogoutTime) {
         this.lastLogoutTime = lastLogoutTime;
         return this;
      }

      public UserQuery build() {
         return new UserQuery(
            this.uid,
            this.uidFuzzy,
            this.email,
            this.emailFuzzy,
            this.nickName,
            this.nickNameFuzzy,
            this.privacyLevel,
            this.gender,
            this.status,
            this.createDate,
            this.lastLoginDate,
            this.lastLogoutTime
         );
      }

      @Override
      public String toString() {
         return "UserQuery.UserQueryBuilder(uid="
            + this.uid
            + ", uidFuzzy="
            + this.uidFuzzy
            + ", email="
            + this.email
            + ", emailFuzzy="
            + this.emailFuzzy
            + ", nickName="
            + this.nickName
            + ", nickNameFuzzy="
            + this.nickNameFuzzy
            + ", privacyLevel="
            + this.privacyLevel
            + ", gender="
            + this.gender
            + ", status="
            + this.status
            + ", createDate="
            + this.createDate
            + ", lastLoginDate="
            + this.lastLoginDate
            + ", lastLogoutTime="
            + this.lastLogoutTime
            + ")";
      }
   }
}
