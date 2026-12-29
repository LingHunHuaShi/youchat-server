package com.zzh.youchatbackend.module.auth.entity.vo;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterVO {
   @NotBlank(
      message = "Email cannot be empty"
   )
   @Email(
      message = "Invalid email format"
   )
   @Size(
      max = 254,
      message = "Email is too long"
   )
   private String email;
   @NotBlank(
      message = "Nickname cannot be empty"
   )
   @Size(
      min = 1,
      max = 32,
      message = "Nickname must be 1 to 32 characters"
   )
   @JsonAlias({"nickname"})
   private String nickName;
   @NotBlank(
      message = "Password cannot be empty"
   )
   @Size(
      min = 8,
      max = 72,
      message = "Password length must be between 8 and 72 characters"
   )
   private String password;
   @NotBlank(
      message = "Captcha code is required"
   )
   private String captchaCode;
   @NotBlank(
      message = "Captcha image UUID is required"
   )
   private String captchaImgUuid;

   public static RegisterVO.RegisterVOBuilder builder() {
      return new RegisterVO.RegisterVOBuilder();
   }

   public String getEmail() {
      return this.email;
   }

   public String getNickName() {
      return this.nickName;
   }

   public String getPassword() {
      return this.password;
   }

   public String getCaptchaCode() {
      return this.captchaCode;
   }

   public String getCaptchaImgUuid() {
      return this.captchaImgUuid;
   }

   public void setEmail(final String email) {
      this.email = email;
   }

   @JsonAlias({"nickname"})
   public void setNickName(final String nickName) {
      this.nickName = nickName;
   }

   public void setPassword(final String password) {
      this.password = password;
   }

   public void setCaptchaCode(final String captchaCode) {
      this.captchaCode = captchaCode;
   }

   public void setCaptchaImgUuid(final String captchaImgUuid) {
      this.captchaImgUuid = captchaImgUuid;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof RegisterVO other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$email = this.getEmail();
         Object other$email = other.getEmail();
         if (this$email == null ? other$email == null : this$email.equals(other$email)) {
            Object this$nickName = this.getNickName();
            Object other$nickName = other.getNickName();
            if (this$nickName == null ? other$nickName == null : this$nickName.equals(other$nickName)) {
               Object this$password = this.getPassword();
               Object other$password = other.getPassword();
               if (this$password == null ? other$password == null : this$password.equals(other$password)) {
                  Object this$captchaCode = this.getCaptchaCode();
                  Object other$captchaCode = other.getCaptchaCode();
                  if (this$captchaCode == null ? other$captchaCode == null : this$captchaCode.equals(other$captchaCode)) {
                     Object this$captchaImgUuid = this.getCaptchaImgUuid();
                     Object other$captchaImgUuid = other.getCaptchaImgUuid();
                     return this$captchaImgUuid == null ? other$captchaImgUuid == null : this$captchaImgUuid.equals(other$captchaImgUuid);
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
      return other instanceof RegisterVO;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $email = this.getEmail();
      result = result * 59 + ($email == null ? 43 : $email.hashCode());
      Object $nickName = this.getNickName();
      result = result * 59 + ($nickName == null ? 43 : $nickName.hashCode());
      Object $password = this.getPassword();
      result = result * 59 + ($password == null ? 43 : $password.hashCode());
      Object $captchaCode = this.getCaptchaCode();
      result = result * 59 + ($captchaCode == null ? 43 : $captchaCode.hashCode());
      Object $captchaImgUuid = this.getCaptchaImgUuid();
      return result * 59 + ($captchaImgUuid == null ? 43 : $captchaImgUuid.hashCode());
   }

   @Override
   public String toString() {
      return "RegisterVO(email="
         + this.getEmail()
         + ", nickName="
         + this.getNickName()
         + ", password="
         + this.getPassword()
         + ", captchaCode="
         + this.getCaptchaCode()
         + ", captchaImgUuid="
         + this.getCaptchaImgUuid()
         + ")";
   }

   public RegisterVO() {
   }

   public RegisterVO(final String email, final String nickName, final String password, final String captchaCode, final String captchaImgUuid) {
      this.email = email;
      this.nickName = nickName;
      this.password = password;
      this.captchaCode = captchaCode;
      this.captchaImgUuid = captchaImgUuid;
   }

   public static class RegisterVOBuilder {
      private String email;
      private String nickName;
      private String password;
      private String captchaCode;
      private String captchaImgUuid;

      RegisterVOBuilder() {
      }

      public RegisterVO.RegisterVOBuilder email(final String email) {
         this.email = email;
         return this;
      }

      @JsonAlias({"nickname"})
      public RegisterVO.RegisterVOBuilder nickName(final String nickName) {
         this.nickName = nickName;
         return this;
      }

      public RegisterVO.RegisterVOBuilder password(final String password) {
         this.password = password;
         return this;
      }

      public RegisterVO.RegisterVOBuilder captchaCode(final String captchaCode) {
         this.captchaCode = captchaCode;
         return this;
      }

      public RegisterVO.RegisterVOBuilder captchaImgUuid(final String captchaImgUuid) {
         this.captchaImgUuid = captchaImgUuid;
         return this;
      }

      public RegisterVO build() {
         return new RegisterVO(this.email, this.nickName, this.password, this.captchaCode, this.captchaImgUuid);
      }

      @Override
      public String toString() {
         return "RegisterVO.RegisterVOBuilder(email="
            + this.email
            + ", nickName="
            + this.nickName
            + ", password="
            + this.password
            + ", captchaCode="
            + this.captchaCode
            + ", captchaImgUuid="
            + this.captchaImgUuid
            + ")";
      }
   }
}
