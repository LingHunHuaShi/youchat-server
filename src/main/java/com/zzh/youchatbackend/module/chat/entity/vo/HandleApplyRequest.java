package com.zzh.youchatbackend.module.chat.entity.vo;

import jakarta.validation.constraints.NotBlank;

public class HandleApplyRequest {
   @NotBlank(
      message = "action is required (ACCEPT | REJECT | BLOCK)"
   )
   private String action;

   public String getAction() {
      return this.action;
   }

   public void setAction(final String action) {
      this.action = action;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof HandleApplyRequest other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$action = this.getAction();
         Object other$action = other.getAction();
         return this$action == null ? other$action == null : this$action.equals(other$action);
      }
   }

   protected boolean canEqual(final Object other) {
      return other instanceof HandleApplyRequest;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $action = this.getAction();
      return result * 59 + ($action == null ? 43 : $action.hashCode());
   }

   @Override
   public String toString() {
      return "HandleApplyRequest(action=" + this.getAction() + ")";
   }

   public HandleApplyRequest() {
   }

   public HandleApplyRequest(final String action) {
      this.action = action;
   }
}
