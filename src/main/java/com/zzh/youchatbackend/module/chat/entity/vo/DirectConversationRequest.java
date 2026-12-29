package com.zzh.youchatbackend.module.chat.entity.vo;

import jakarta.validation.constraints.NotBlank;

public class DirectConversationRequest {
   @NotBlank(
      message = "peerUid is required"
   )
   private String peerUid;

   public String getPeerUid() {
      return this.peerUid;
   }

   public void setPeerUid(final String peerUid) {
      this.peerUid = peerUid;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof DirectConversationRequest other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$peerUid = this.getPeerUid();
         Object other$peerUid = other.getPeerUid();
         return this$peerUid == null ? other$peerUid == null : this$peerUid.equals(other$peerUid);
      }
   }

   protected boolean canEqual(final Object other) {
      return other instanceof DirectConversationRequest;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $peerUid = this.getPeerUid();
      return result * 59 + ($peerUid == null ? 43 : $peerUid.hashCode());
   }

   @Override
   public String toString() {
      return "DirectConversationRequest(peerUid=" + this.getPeerUid() + ")";
   }

   public DirectConversationRequest() {
   }

   public DirectConversationRequest(final String peerUid) {
      this.peerUid = peerUid;
   }
}
