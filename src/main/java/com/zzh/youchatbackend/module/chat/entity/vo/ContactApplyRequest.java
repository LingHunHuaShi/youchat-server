package com.zzh.youchatbackend.module.chat.entity.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ContactApplyRequest {
   @NotBlank(
      message = "targetUid is required"
   )
   private String targetUid;
   @Size(
      max = 200,
      message = "applyInfo must be at most 200 characters"
   )
   private String applyInfo;

   public String getTargetUid() {
      return this.targetUid;
   }

   public String getApplyInfo() {
      return this.applyInfo;
   }

   public void setTargetUid(final String targetUid) {
      this.targetUid = targetUid;
   }

   public void setApplyInfo(final String applyInfo) {
      this.applyInfo = applyInfo;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof ContactApplyRequest other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$targetUid = this.getTargetUid();
         Object other$targetUid = other.getTargetUid();
         if (this$targetUid == null ? other$targetUid == null : this$targetUid.equals(other$targetUid)) {
            Object this$applyInfo = this.getApplyInfo();
            Object other$applyInfo = other.getApplyInfo();
            return this$applyInfo == null ? other$applyInfo == null : this$applyInfo.equals(other$applyInfo);
         } else {
            return false;
         }
      }
   }

   protected boolean canEqual(final Object other) {
      return other instanceof ContactApplyRequest;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $targetUid = this.getTargetUid();
      result = result * 59 + ($targetUid == null ? 43 : $targetUid.hashCode());
      Object $applyInfo = this.getApplyInfo();
      return result * 59 + ($applyInfo == null ? 43 : $applyInfo.hashCode());
   }

   @Override
   public String toString() {
      return "ContactApplyRequest(targetUid=" + this.getTargetUid() + ", applyInfo=" + this.getApplyInfo() + ")";
   }

   public ContactApplyRequest() {
   }

   public ContactApplyRequest(final String targetUid, final String applyInfo) {
      this.targetUid = targetUid;
      this.applyInfo = applyInfo;
   }
}
