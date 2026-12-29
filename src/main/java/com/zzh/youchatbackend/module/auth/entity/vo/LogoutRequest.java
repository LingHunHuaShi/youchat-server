package com.zzh.youchatbackend.module.auth.entity.vo;


public class LogoutRequest {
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
      } else if (!(o instanceof LogoutRequest other)) {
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
      return other instanceof LogoutRequest;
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
      return "LogoutRequest(refreshToken=" + this.getRefreshToken() + ")";
   }

   public LogoutRequest() {
   }

   public LogoutRequest(final String refreshToken) {
      this.refreshToken = refreshToken;
   }
}
