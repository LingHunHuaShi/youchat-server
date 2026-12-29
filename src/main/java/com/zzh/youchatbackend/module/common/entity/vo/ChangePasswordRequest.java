package com.zzh.youchatbackend.module.common.entity.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ChangePasswordRequest {
   @NotBlank(
      message = "Current password is required"
   )
   private String oldPassword;
   @NotBlank(
      message = "New password is required"
   )
   @Size(
      min = 8,
      max = 72,
      message = "New password length must be between 8 and 72 characters"
   )
   private String newPassword;
   private String currentRefreshToken;

   public String getOldPassword() {
      return this.oldPassword;
   }

   public String getNewPassword() {
      return this.newPassword;
   }

   public String getCurrentRefreshToken() {
      return this.currentRefreshToken;
   }

   public void setOldPassword(final String oldPassword) {
      this.oldPassword = oldPassword;
   }

   public void setNewPassword(final String newPassword) {
      this.newPassword = newPassword;
   }

   public void setCurrentRefreshToken(final String currentRefreshToken) {
      this.currentRefreshToken = currentRefreshToken;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof ChangePasswordRequest other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$oldPassword = this.getOldPassword();
         Object other$oldPassword = other.getOldPassword();
         if (this$oldPassword == null ? other$oldPassword == null : this$oldPassword.equals(other$oldPassword)) {
            Object this$newPassword = this.getNewPassword();
            Object other$newPassword = other.getNewPassword();
            if (this$newPassword == null ? other$newPassword == null : this$newPassword.equals(other$newPassword)) {
               Object this$currentRefreshToken = this.getCurrentRefreshToken();
               Object other$currentRefreshToken = other.getCurrentRefreshToken();
               return this$currentRefreshToken == null ? other$currentRefreshToken == null : this$currentRefreshToken.equals(other$currentRefreshToken);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   protected boolean canEqual(final Object other) {
      return other instanceof ChangePasswordRequest;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $oldPassword = this.getOldPassword();
      result = result * 59 + ($oldPassword == null ? 43 : $oldPassword.hashCode());
      Object $newPassword = this.getNewPassword();
      result = result * 59 + ($newPassword == null ? 43 : $newPassword.hashCode());
      Object $currentRefreshToken = this.getCurrentRefreshToken();
      return result * 59 + ($currentRefreshToken == null ? 43 : $currentRefreshToken.hashCode());
   }

   @Override
   public String toString() {
      return "ChangePasswordRequest(oldPassword="
         + this.getOldPassword()
         + ", newPassword="
         + this.getNewPassword()
         + ", currentRefreshToken="
         + this.getCurrentRefreshToken()
         + ")";
   }

   public ChangePasswordRequest() {
   }

   public ChangePasswordRequest(final String oldPassword, final String newPassword) {
      this(oldPassword, newPassword, null);
   }

   public ChangePasswordRequest(final String oldPassword, final String newPassword, final String currentRefreshToken) {
      this.oldPassword = oldPassword;
      this.newPassword = newPassword;
      this.currentRefreshToken = currentRefreshToken;
   }
}
