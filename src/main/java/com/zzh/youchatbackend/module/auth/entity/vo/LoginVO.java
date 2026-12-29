package com.zzh.youchatbackend.module.auth.entity.vo;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LoginVO {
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
   @Size(
      max = 128,
      message = "Device ID is too long"
   )
   private String deviceId;

   public static LoginVO.LoginVOBuilder builder() {
      return new LoginVO.LoginVOBuilder();
   }

   public String getEmail() {
      return this.email;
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

   public String getDeviceId() {
      return this.deviceId;
   }

   public void setEmail(final String email) {
      this.email = email;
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

   public void setDeviceId(final String deviceId) {
      this.deviceId = deviceId;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof LoginVO other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$email = this.getEmail();
         Object other$email = other.getEmail();
         if (this$email == null ? other$email == null : this$email.equals(other$email)) {
            Object this$password = this.getPassword();
            Object other$password = other.getPassword();
            if (this$password == null ? other$password == null : this$password.equals(other$password)) {
               Object this$captchaCode = this.getCaptchaCode();
               Object other$captchaCode = other.getCaptchaCode();
               if (this$captchaCode == null ? other$captchaCode == null : this$captchaCode.equals(other$captchaCode)) {
                  Object this$captchaImgUuid = this.getCaptchaImgUuid();
                  Object other$captchaImgUuid = other.getCaptchaImgUuid();
                  if (this$captchaImgUuid == null ? other$captchaImgUuid == null : this$captchaImgUuid.equals(other$captchaImgUuid)) {
                     Object this$deviceId = this.getDeviceId();
                     Object other$deviceId = other.getDeviceId();
                     return this$deviceId == null ? other$deviceId == null : this$deviceId.equals(other$deviceId);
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
      return other instanceof LoginVO;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $email = this.getEmail();
      result = result * 59 + ($email == null ? 43 : $email.hashCode());
      Object $password = this.getPassword();
      result = result * 59 + ($password == null ? 43 : $password.hashCode());
      Object $captchaCode = this.getCaptchaCode();
      result = result * 59 + ($captchaCode == null ? 43 : $captchaCode.hashCode());
      Object $captchaImgUuid = this.getCaptchaImgUuid();
      result = result * 59 + ($captchaImgUuid == null ? 43 : $captchaImgUuid.hashCode());
      Object $deviceId = this.getDeviceId();
      return result * 59 + ($deviceId == null ? 43 : $deviceId.hashCode());
   }

   @Override
   public String toString() {
      return "LoginVO(email="
         + this.getEmail()
         + ", password="
         + this.getPassword()
         + ", captchaCode="
         + this.getCaptchaCode()
         + ", captchaImgUuid="
         + this.getCaptchaImgUuid()
         + ", deviceId="
         + this.getDeviceId()
         + ")";
   }

   public LoginVO() {
   }

   public LoginVO(final String email, final String password, final String captchaCode, final String captchaImgUuid) {
      this(email, password, captchaCode, captchaImgUuid, null);
   }

   public LoginVO(final String email, final String password, final String captchaCode, final String captchaImgUuid, final String deviceId) {
      this.email = email;
      this.password = password;
      this.captchaCode = captchaCode;
      this.captchaImgUuid = captchaImgUuid;
      this.deviceId = deviceId;
   }

   public static class LoginVOBuilder {
      private String email;
      private String password;
      private String captchaCode;
      private String captchaImgUuid;
      private String deviceId;

      LoginVOBuilder() {
      }

      public LoginVO.LoginVOBuilder email(final String email) {
         this.email = email;
         return this;
      }

      public LoginVO.LoginVOBuilder password(final String password) {
         this.password = password;
         return this;
      }

      public LoginVO.LoginVOBuilder captchaCode(final String captchaCode) {
         this.captchaCode = captchaCode;
         return this;
      }

      public LoginVO.LoginVOBuilder captchaImgUuid(final String captchaImgUuid) {
         this.captchaImgUuid = captchaImgUuid;
         return this;
      }

      public LoginVO.LoginVOBuilder deviceId(final String deviceId) {
         this.deviceId = deviceId;
         return this;
      }

      public LoginVO build() {
         return new LoginVO(this.email, this.password, this.captchaCode, this.captchaImgUuid, this.deviceId);
      }

      @Override
      public String toString() {
         return "LoginVO.LoginVOBuilder(email="
            + this.email
            + ", password="
            + this.password
            + ", captchaCode="
            + this.captchaCode
            + ", captchaImgUuid="
            + this.captchaImgUuid
            + ", deviceId="
            + this.deviceId
            + ")";
      }
   }
}
