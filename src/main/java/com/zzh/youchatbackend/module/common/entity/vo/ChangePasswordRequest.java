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

   public String getOldPassword() {
      return this.oldPassword;
   }

   public String getNewPassword() {
      return this.newPassword;
   }

   public void setOldPassword(final String oldPassword) {
      this.oldPassword = oldPassword;
   }

   public void setNewPassword(final String newPassword) {
      this.newPassword = newPassword;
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
            return this$newPassword == null ? other$newPassword == null : this$newPassword.equals(other$newPassword);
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
      return result * 59 + ($newPassword == null ? 43 : $newPassword.hashCode());
   }

   @Override
   public String toString() {
      return "ChangePasswordRequest(oldPassword=" + this.getOldPassword() + ", newPassword=" + this.getNewPassword() + ")";
   }

   public ChangePasswordRequest() {
   }

   public ChangePasswordRequest(final String oldPassword, final String newPassword) {
      this.oldPassword = oldPassword;
      this.newPassword = newPassword;
   }
}
