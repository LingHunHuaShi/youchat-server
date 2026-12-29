package com.zzh.youchatbackend.module.chat.entity.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SendMessageRequest {
   @NotBlank(
      message = "clientMsgId is required"
   )
   @Size(
      max = 64,
      message = "clientMsgId is too long"
   )
   private String clientMsgId;
   @NotBlank(
      message = "content cannot be empty"
   )
   @Size(
      max = 4000,
      message = "Message content exceeds 4000 characters"
   )
   private String content;
   private String msgType;

   public String getClientMsgId() {
      return this.clientMsgId;
   }

   public String getContent() {
      return this.content;
   }

   public String getMsgType() {
      return this.msgType;
   }

   public void setClientMsgId(final String clientMsgId) {
      this.clientMsgId = clientMsgId;
   }

   public void setContent(final String content) {
      this.content = content;
   }

   public void setMsgType(final String msgType) {
      this.msgType = msgType;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof SendMessageRequest other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$clientMsgId = this.getClientMsgId();
         Object other$clientMsgId = other.getClientMsgId();
         if (this$clientMsgId == null ? other$clientMsgId == null : this$clientMsgId.equals(other$clientMsgId)) {
            Object this$content = this.getContent();
            Object other$content = other.getContent();
            if (this$content == null ? other$content == null : this$content.equals(other$content)) {
               Object this$msgType = this.getMsgType();
               Object other$msgType = other.getMsgType();
               return this$msgType == null ? other$msgType == null : this$msgType.equals(other$msgType);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   protected boolean canEqual(final Object other) {
      return other instanceof SendMessageRequest;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $clientMsgId = this.getClientMsgId();
      result = result * 59 + ($clientMsgId == null ? 43 : $clientMsgId.hashCode());
      Object $content = this.getContent();
      result = result * 59 + ($content == null ? 43 : $content.hashCode());
      Object $msgType = this.getMsgType();
      return result * 59 + ($msgType == null ? 43 : $msgType.hashCode());
   }

   @Override
   public String toString() {
      return "SendMessageRequest(clientMsgId=" + this.getClientMsgId() + ", content=" + this.getContent() + ", msgType=" + this.getMsgType() + ")";
   }

   public SendMessageRequest() {
   }

   public SendMessageRequest(final String clientMsgId, final String content, final String msgType) {
      this.clientMsgId = clientMsgId;
      this.content = content;
      this.msgType = msgType;
   }
}
