package com.zzh.youchatbackend.module.chat.entity.po;


public class ChatMessage {
   private String msgId;
   private String conversationId;
   private long seq;
   private String clientMsgId;
   private String senderUid;
   private String receiverUid;
   private String msgType;
   private String content;
   private long createdAt;

   public static ChatMessage.ChatMessageBuilder builder() {
      return new ChatMessage.ChatMessageBuilder();
   }

   public String getMsgId() {
      return this.msgId;
   }

   public String getConversationId() {
      return this.conversationId;
   }

   public long getSeq() {
      return this.seq;
   }

   public String getClientMsgId() {
      return this.clientMsgId;
   }

   public String getSenderUid() {
      return this.senderUid;
   }

   public String getReceiverUid() {
      return this.receiverUid;
   }

   public String getMsgType() {
      return this.msgType;
   }

   public String getContent() {
      return this.content;
   }

   public long getCreatedAt() {
      return this.createdAt;
   }

   public void setMsgId(final String msgId) {
      this.msgId = msgId;
   }

   public void setConversationId(final String conversationId) {
      this.conversationId = conversationId;
   }

   public void setSeq(final long seq) {
      this.seq = seq;
   }

   public void setClientMsgId(final String clientMsgId) {
      this.clientMsgId = clientMsgId;
   }

   public void setSenderUid(final String senderUid) {
      this.senderUid = senderUid;
   }

   public void setReceiverUid(final String receiverUid) {
      this.receiverUid = receiverUid;
   }

   public void setMsgType(final String msgType) {
      this.msgType = msgType;
   }

   public void setContent(final String content) {
      this.content = content;
   }

   public void setCreatedAt(final long createdAt) {
      this.createdAt = createdAt;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof ChatMessage other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (this.getSeq() != other.getSeq()) {
         return false;
      } else if (this.getCreatedAt() != other.getCreatedAt()) {
         return false;
      } else {
         Object this$msgId = this.getMsgId();
         Object other$msgId = other.getMsgId();
         if (this$msgId == null ? other$msgId == null : this$msgId.equals(other$msgId)) {
            Object this$conversationId = this.getConversationId();
            Object other$conversationId = other.getConversationId();
            if (this$conversationId == null ? other$conversationId == null : this$conversationId.equals(other$conversationId)) {
               Object this$clientMsgId = this.getClientMsgId();
               Object other$clientMsgId = other.getClientMsgId();
               if (this$clientMsgId == null ? other$clientMsgId == null : this$clientMsgId.equals(other$clientMsgId)) {
                  Object this$senderUid = this.getSenderUid();
                  Object other$senderUid = other.getSenderUid();
                  if (this$senderUid == null ? other$senderUid == null : this$senderUid.equals(other$senderUid)) {
                     Object this$receiverUid = this.getReceiverUid();
                     Object other$receiverUid = other.getReceiverUid();
                     if (this$receiverUid == null ? other$receiverUid == null : this$receiverUid.equals(other$receiverUid)) {
                        Object this$msgType = this.getMsgType();
                        Object other$msgType = other.getMsgType();
                        if (this$msgType == null ? other$msgType == null : this$msgType.equals(other$msgType)) {
                           Object this$content = this.getContent();
                           Object other$content = other.getContent();
                           return this$content == null ? other$content == null : this$content.equals(other$content);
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
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   protected boolean canEqual(final Object other) {
      return other instanceof ChatMessage;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      long $seq = this.getSeq();
      result = result * 59 + (int)($seq >>> 32 ^ $seq);
      long $createdAt = this.getCreatedAt();
      result = result * 59 + (int)($createdAt >>> 32 ^ $createdAt);
      Object $msgId = this.getMsgId();
      result = result * 59 + ($msgId == null ? 43 : $msgId.hashCode());
      Object $conversationId = this.getConversationId();
      result = result * 59 + ($conversationId == null ? 43 : $conversationId.hashCode());
      Object $clientMsgId = this.getClientMsgId();
      result = result * 59 + ($clientMsgId == null ? 43 : $clientMsgId.hashCode());
      Object $senderUid = this.getSenderUid();
      result = result * 59 + ($senderUid == null ? 43 : $senderUid.hashCode());
      Object $receiverUid = this.getReceiverUid();
      result = result * 59 + ($receiverUid == null ? 43 : $receiverUid.hashCode());
      Object $msgType = this.getMsgType();
      result = result * 59 + ($msgType == null ? 43 : $msgType.hashCode());
      Object $content = this.getContent();
      return result * 59 + ($content == null ? 43 : $content.hashCode());
   }

   @Override
   public String toString() {
      return "ChatMessage(msgId="
         + this.getMsgId()
         + ", conversationId="
         + this.getConversationId()
         + ", seq="
         + this.getSeq()
         + ", clientMsgId="
         + this.getClientMsgId()
         + ", senderUid="
         + this.getSenderUid()
         + ", receiverUid="
         + this.getReceiverUid()
         + ", msgType="
         + this.getMsgType()
         + ", content="
         + this.getContent()
         + ", createdAt="
         + this.getCreatedAt()
         + ")";
   }

   public ChatMessage() {
   }

   public ChatMessage(
      final String msgId,
      final String conversationId,
      final long seq,
      final String clientMsgId,
      final String senderUid,
      final String receiverUid,
      final String msgType,
      final String content,
      final long createdAt
   ) {
      this.msgId = msgId;
      this.conversationId = conversationId;
      this.seq = seq;
      this.clientMsgId = clientMsgId;
      this.senderUid = senderUid;
      this.receiverUid = receiverUid;
      this.msgType = msgType;
      this.content = content;
      this.createdAt = createdAt;
   }

   public static class ChatMessageBuilder {
      private String msgId;
      private String conversationId;
      private long seq;
      private String clientMsgId;
      private String senderUid;
      private String receiverUid;
      private String msgType;
      private String content;
      private long createdAt;

      ChatMessageBuilder() {
      }

      public ChatMessage.ChatMessageBuilder msgId(final String msgId) {
         this.msgId = msgId;
         return this;
      }

      public ChatMessage.ChatMessageBuilder conversationId(final String conversationId) {
         this.conversationId = conversationId;
         return this;
      }

      public ChatMessage.ChatMessageBuilder seq(final long seq) {
         this.seq = seq;
         return this;
      }

      public ChatMessage.ChatMessageBuilder clientMsgId(final String clientMsgId) {
         this.clientMsgId = clientMsgId;
         return this;
      }

      public ChatMessage.ChatMessageBuilder senderUid(final String senderUid) {
         this.senderUid = senderUid;
         return this;
      }

      public ChatMessage.ChatMessageBuilder receiverUid(final String receiverUid) {
         this.receiverUid = receiverUid;
         return this;
      }

      public ChatMessage.ChatMessageBuilder msgType(final String msgType) {
         this.msgType = msgType;
         return this;
      }

      public ChatMessage.ChatMessageBuilder content(final String content) {
         this.content = content;
         return this;
      }

      public ChatMessage.ChatMessageBuilder createdAt(final long createdAt) {
         this.createdAt = createdAt;
         return this;
      }

      public ChatMessage build() {
         return new ChatMessage(
            this.msgId, this.conversationId, this.seq, this.clientMsgId, this.senderUid, this.receiverUid, this.msgType, this.content, this.createdAt
         );
      }

      @Override
      public String toString() {
         return "ChatMessage.ChatMessageBuilder(msgId="
            + this.msgId
            + ", conversationId="
            + this.conversationId
            + ", seq="
            + this.seq
            + ", clientMsgId="
            + this.clientMsgId
            + ", senderUid="
            + this.senderUid
            + ", receiverUid="
            + this.receiverUid
            + ", msgType="
            + this.msgType
            + ", content="
            + this.content
            + ", createdAt="
            + this.createdAt
            + ")";
      }
   }
}
