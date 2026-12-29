package com.zzh.youchatbackend.module.auth.entity.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RefreshRequest {
   @NotBlank(
      message = "Refresh token is required"
   )
   private String refreshToken;
   @Size(
      max = 128,
      message = "Device ID is too long"
   )
   private String deviceId;

   public String getRefreshToken() {
      return this.refreshToken;
   }

   public String getDeviceId() {
      return this.deviceId;
   }

   public void setRefreshToken(final String refreshToken) {
      this.refreshToken = refreshToken;
   }

   public void setDeviceId(final String deviceId) {
      this.deviceId = deviceId;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof RefreshRequest other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$refreshToken = this.getRefreshToken();
         Object other$refreshToken = other.getRefreshToken();
         if (this$refreshToken == null ? other$refreshToken == null : this$refreshToken.equals(other$refreshToken)) {
            Object this$deviceId = this.getDeviceId();
            Object other$deviceId = other.getDeviceId();
            return this$deviceId == null ? other$deviceId == null : this$deviceId.equals(other$deviceId);
         } else {
            return false;
         }
      }
   }

   protected boolean canEqual(final Object other) {
      return other instanceof RefreshRequest;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $refreshToken = this.getRefreshToken();
      result = result * 59 + ($refreshToken == null ? 43 : $refreshToken.hashCode());
      Object $deviceId = this.getDeviceId();
      return result * 59 + ($deviceId == null ? 43 : $deviceId.hashCode());
   }

   @Override
   public String toString() {
      return "RefreshRequest(refreshToken=" + this.getRefreshToken() + ", deviceId=" + this.getDeviceId() + ")";
   }

   public RefreshRequest() {
   }

   public RefreshRequest(final String refreshToken) {
      this(refreshToken, null);
   }

   public RefreshRequest(final String refreshToken, final String deviceId) {
      this.refreshToken = refreshToken;
      this.deviceId = deviceId;
   }
}
