package com.zzh.youchatbackend.module.auth.entity.vo;

import java.io.Serializable;

public class UserTokenVO implements Serializable {
   public static final long serialVersionUID = 1L;
   private String uid;
   private String token;
   private String refreshToken;
   private long expiresIn;
   private String email;
   private String nickname;
   private Boolean isAdmin;

   public static UserTokenVO.UserTokenVOBuilder builder() {
      return new UserTokenVO.UserTokenVOBuilder();
   }

   public String getUid() {
      return this.uid;
   }

   public String getToken() {
      return this.token;
   }

   public String getRefreshToken() {
      return this.refreshToken;
   }

   public long getExpiresIn() {
      return this.expiresIn;
   }

   public String getEmail() {
      return this.email;
   }

   public String getNickname() {
      return this.nickname;
   }

   public Boolean getIsAdmin() {
      return this.isAdmin;
   }

   public void setUid(final String uid) {
      this.uid = uid;
   }

   public void setToken(final String token) {
      this.token = token;
   }

   public void setRefreshToken(final String refreshToken) {
      this.refreshToken = refreshToken;
   }

   public void setExpiresIn(final long expiresIn) {
      this.expiresIn = expiresIn;
   }

   public void setEmail(final String email) {
      this.email = email;
   }

   public void setNickname(final String nickname) {
      this.nickname = nickname;
   }

   public void setIsAdmin(final Boolean isAdmin) {
      this.isAdmin = isAdmin;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof UserTokenVO other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (this.getExpiresIn() != other.getExpiresIn()) {
         return false;
      } else {
         Object this$isAdmin = this.getIsAdmin();
         Object other$isAdmin = other.getIsAdmin();
         if (this$isAdmin == null ? other$isAdmin == null : this$isAdmin.equals(other$isAdmin)) {
            Object this$uid = this.getUid();
            Object other$uid = other.getUid();
            if (this$uid == null ? other$uid == null : this$uid.equals(other$uid)) {
               Object this$token = this.getToken();
               Object other$token = other.getToken();
               if (this$token == null ? other$token == null : this$token.equals(other$token)) {
                  Object this$refreshToken = this.getRefreshToken();
                  Object other$refreshToken = other.getRefreshToken();
                  if (this$refreshToken == null ? other$refreshToken == null : this$refreshToken.equals(other$refreshToken)) {
                     Object this$email = this.getEmail();
                     Object other$email = other.getEmail();
                     if (this$email == null ? other$email == null : this$email.equals(other$email)) {
                        Object this$nickname = this.getNickname();
                        Object other$nickname = other.getNickname();
                        return this$nickname == null ? other$nickname == null : this$nickname.equals(other$nickname);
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
      return other instanceof UserTokenVO;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      long $expiresIn = this.getExpiresIn();
      result = result * 59 + (int)($expiresIn >>> 32 ^ $expiresIn);
      Object $isAdmin = this.getIsAdmin();
      result = result * 59 + ($isAdmin == null ? 43 : $isAdmin.hashCode());
      Object $uid = this.getUid();
      result = result * 59 + ($uid == null ? 43 : $uid.hashCode());
      Object $token = this.getToken();
      result = result * 59 + ($token == null ? 43 : $token.hashCode());
      Object $refreshToken = this.getRefreshToken();
      result = result * 59 + ($refreshToken == null ? 43 : $refreshToken.hashCode());
      Object $email = this.getEmail();
      result = result * 59 + ($email == null ? 43 : $email.hashCode());
      Object $nickname = this.getNickname();
      return result * 59 + ($nickname == null ? 43 : $nickname.hashCode());
   }

   @Override
   public String toString() {
      return "UserTokenVO(uid="
         + this.getUid()
         + ", token="
         + this.getToken()
         + ", refreshToken="
         + this.getRefreshToken()
         + ", expiresIn="
         + this.getExpiresIn()
         + ", email="
         + this.getEmail()
         + ", nickname="
         + this.getNickname()
         + ", isAdmin="
         + this.getIsAdmin()
         + ")";
   }

   public UserTokenVO() {
   }

   public UserTokenVO(
      final String uid, final String token, final String refreshToken, final long expiresIn, final String email, final String nickname, final Boolean isAdmin
   ) {
      this.uid = uid;
      this.token = token;
      this.refreshToken = refreshToken;
      this.expiresIn = expiresIn;
      this.email = email;
      this.nickname = nickname;
      this.isAdmin = isAdmin;
   }

   public static class UserTokenVOBuilder {
      private String uid;
      private String token;
      private String refreshToken;
      private long expiresIn;
      private String email;
      private String nickname;
      private Boolean isAdmin;

      UserTokenVOBuilder() {
      }

      public UserTokenVO.UserTokenVOBuilder uid(final String uid) {
         this.uid = uid;
         return this;
      }

      public UserTokenVO.UserTokenVOBuilder token(final String token) {
         this.token = token;
         return this;
      }

      public UserTokenVO.UserTokenVOBuilder refreshToken(final String refreshToken) {
         this.refreshToken = refreshToken;
         return this;
      }

      public UserTokenVO.UserTokenVOBuilder expiresIn(final long expiresIn) {
         this.expiresIn = expiresIn;
         return this;
      }

      public UserTokenVO.UserTokenVOBuilder email(final String email) {
         this.email = email;
         return this;
      }

      public UserTokenVO.UserTokenVOBuilder nickname(final String nickname) {
         this.nickname = nickname;
         return this;
      }

      public UserTokenVO.UserTokenVOBuilder isAdmin(final Boolean isAdmin) {
         this.isAdmin = isAdmin;
         return this;
      }

      public UserTokenVO build() {
         return new UserTokenVO(this.uid, this.token, this.refreshToken, this.expiresIn, this.email, this.nickname, this.isAdmin);
      }

      @Override
      public String toString() {
         return "UserTokenVO.UserTokenVOBuilder(uid="
            + this.uid
            + ", token="
            + this.token
            + ", refreshToken="
            + this.refreshToken
            + ", expiresIn="
            + this.expiresIn
            + ", email="
            + this.email
            + ", nickname="
            + this.nickname
            + ", isAdmin="
            + this.isAdmin
            + ")";
      }
   }
}
