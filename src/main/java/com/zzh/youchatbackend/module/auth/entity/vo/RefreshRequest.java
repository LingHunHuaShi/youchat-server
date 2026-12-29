package com.zzh.youchatbackend.module.auth.entity.vo;

import jakarta.validation.constraints.NotBlank;

public class RefreshRequest {
   @NotBlank(
      message = "Refresh token is required"
   )
   private String refreshToken;

   public String getRefreshToken() {
      return this.refreshToken;
   }

   public void setRefreshToken(final String refreshToken) {
      this.refreshToken = refreshToken;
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
         return this$refreshToken == null ? other$refreshToken == null : this$refreshToken.equals(other$refreshToken);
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
      return result * 59 + ($refreshToken == null ? 43 : $refreshToken.hashCode());
   }

   @Override
   public String toString() {
      return "RefreshRequest(refreshToken=" + this.getRefreshToken() + ")";
   }

   public RefreshRequest() {
   }

   public RefreshRequest(final String refreshToken) {
      this.refreshToken = refreshToken;
   }
}
