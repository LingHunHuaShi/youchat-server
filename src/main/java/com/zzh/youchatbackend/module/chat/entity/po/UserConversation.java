package com.zzh.youchatbackend.module.chat.entity.po;


public class UserConversation {
   private String uid;
   private String conversationId;
   private String peerUid;
   private String type;
   private int unreadCount;
   private long lastReadSeq;
   private long lastSeq;
   private String lastMessagePreview;
   private String lastMessageSenderUid;
   private long lastMessageTime;
   private long updatedAt;

   public static UserConversation.UserConversationBuilder builder() {
      return new UserConversation.UserConversationBuilder();
   }

   public String getUid() {
      return this.uid;
   }

   public String getConversationId() {
      return this.conversationId;
   }

   public String getPeerUid() {
      return this.peerUid;
   }

   public String getType() {
      return this.type;
   }

   public int getUnreadCount() {
      return this.unreadCount;
   }

   public long getLastReadSeq() {
      return this.lastReadSeq;
   }

   public long getLastSeq() {
      return this.lastSeq;
   }

   public String getLastMessagePreview() {
      return this.lastMessagePreview;
   }

   public String getLastMessageSenderUid() {
      return this.lastMessageSenderUid;
   }

   public long getLastMessageTime() {
      return this.lastMessageTime;
   }

   public long getUpdatedAt() {
      return this.updatedAt;
   }

   public void setUid(final String uid) {
      this.uid = uid;
   }

   public void setConversationId(final String conversationId) {
      this.conversationId = conversationId;
   }

   public void setPeerUid(final String peerUid) {
      this.peerUid = peerUid;
   }

   public void setType(final String type) {
      this.type = type;
   }

   public void setUnreadCount(final int unreadCount) {
      this.unreadCount = unreadCount;
   }

   public void setLastReadSeq(final long lastReadSeq) {
      this.lastReadSeq = lastReadSeq;
   }

   public void setLastSeq(final long lastSeq) {
      this.lastSeq = lastSeq;
   }

   public void setLastMessagePreview(final String lastMessagePreview) {
      this.lastMessagePreview = lastMessagePreview;
   }

   public void setLastMessageSenderUid(final String lastMessageSenderUid) {
      this.lastMessageSenderUid = lastMessageSenderUid;
   }

   public void setLastMessageTime(final long lastMessageTime) {
      this.lastMessageTime = lastMessageTime;
   }

   public void setUpdatedAt(final long updatedAt) {
      this.updatedAt = updatedAt;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof UserConversation other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (this.getUnreadCount() != other.getUnreadCount()) {
         return false;
      } else if (this.getLastReadSeq() != other.getLastReadSeq()) {
         return false;
      } else if (this.getLastSeq() != other.getLastSeq()) {
         return false;
      } else if (this.getLastMessageTime() != other.getLastMessageTime()) {
         return false;
      } else if (this.getUpdatedAt() != other.getUpdatedAt()) {
         return false;
      } else {
         Object this$uid = this.getUid();
         Object other$uid = other.getUid();
         if (this$uid == null ? other$uid == null : this$uid.equals(other$uid)) {
            Object this$conversationId = this.getConversationId();
            Object other$conversationId = other.getConversationId();
            if (this$conversationId == null ? other$conversationId == null : this$conversationId.equals(other$conversationId)) {
               Object this$peerUid = this.getPeerUid();
               Object other$peerUid = other.getPeerUid();
               if (this$peerUid == null ? other$peerUid == null : this$peerUid.equals(other$peerUid)) {
                  Object this$type = this.getType();
                  Object other$type = other.getType();
                  if (this$type == null ? other$type == null : this$type.equals(other$type)) {
                     Object this$lastMessagePreview = this.getLastMessagePreview();
                     Object other$lastMessagePreview = other.getLastMessagePreview();
                     if (this$lastMessagePreview == null ? other$lastMessagePreview == null : this$lastMessagePreview.equals(other$lastMessagePreview)) {
                        Object this$lastMessageSenderUid = this.getLastMessageSenderUid();
                        Object other$lastMessageSenderUid = other.getLastMessageSenderUid();
                        return this$lastMessageSenderUid == null
                           ? other$lastMessageSenderUid == null
                           : this$lastMessageSenderUid.equals(other$lastMessageSenderUid);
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
      return other instanceof UserConversation;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getUnreadCount();
      long $lastReadSeq = this.getLastReadSeq();
      result = result * 59 + (int)($lastReadSeq >>> 32 ^ $lastReadSeq);
      long $lastSeq = this.getLastSeq();
      result = result * 59 + (int)($lastSeq >>> 32 ^ $lastSeq);
      long $lastMessageTime = this.getLastMessageTime();
      result = result * 59 + (int)($lastMessageTime >>> 32 ^ $lastMessageTime);
      long $updatedAt = this.getUpdatedAt();
      result = result * 59 + (int)($updatedAt >>> 32 ^ $updatedAt);
      Object $uid = this.getUid();
      result = result * 59 + ($uid == null ? 43 : $uid.hashCode());
      Object $conversationId = this.getConversationId();
      result = result * 59 + ($conversationId == null ? 43 : $conversationId.hashCode());
      Object $peerUid = this.getPeerUid();
      result = result * 59 + ($peerUid == null ? 43 : $peerUid.hashCode());
      Object $type = this.getType();
      result = result * 59 + ($type == null ? 43 : $type.hashCode());
      Object $lastMessagePreview = this.getLastMessagePreview();
      result = result * 59 + ($lastMessagePreview == null ? 43 : $lastMessagePreview.hashCode());
      Object $lastMessageSenderUid = this.getLastMessageSenderUid();
      return result * 59 + ($lastMessageSenderUid == null ? 43 : $lastMessageSenderUid.hashCode());
   }

   @Override
   public String toString() {
      return "UserConversation(uid="
         + this.getUid()
         + ", conversationId="
         + this.getConversationId()
         + ", peerUid="
         + this.getPeerUid()
         + ", type="
         + this.getType()
         + ", unreadCount="
         + this.getUnreadCount()
         + ", lastReadSeq="
         + this.getLastReadSeq()
         + ", lastSeq="
         + this.getLastSeq()
         + ", lastMessagePreview="
         + this.getLastMessagePreview()
         + ", lastMessageSenderUid="
         + this.getLastMessageSenderUid()
         + ", lastMessageTime="
         + this.getLastMessageTime()
         + ", updatedAt="
         + this.getUpdatedAt()
         + ")";
   }

   public UserConversation() {
   }

   public UserConversation(
      final String uid,
      final String conversationId,
      final String peerUid,
      final String type,
      final int unreadCount,
      final long lastReadSeq,
      final long lastSeq,
      final String lastMessagePreview,
      final String lastMessageSenderUid,
      final long lastMessageTime,
      final long updatedAt
   ) {
      this.uid = uid;
      this.conversationId = conversationId;
      this.peerUid = peerUid;
      this.type = type;
      this.unreadCount = unreadCount;
      this.lastReadSeq = lastReadSeq;
      this.lastSeq = lastSeq;
      this.lastMessagePreview = lastMessagePreview;
      this.lastMessageSenderUid = lastMessageSenderUid;
      this.lastMessageTime = lastMessageTime;
      this.updatedAt = updatedAt;
   }

   public static class UserConversationBuilder {
      private String uid;
      private String conversationId;
      private String peerUid;
      private String type;
      private int unreadCount;
      private long lastReadSeq;
      private long lastSeq;
      private String lastMessagePreview;
      private String lastMessageSenderUid;
      private long lastMessageTime;
      private long updatedAt;

      UserConversationBuilder() {
      }

      public UserConversation.UserConversationBuilder uid(final String uid) {
         this.uid = uid;
         return this;
      }

      public UserConversation.UserConversationBuilder conversationId(final String conversationId) {
         this.conversationId = conversationId;
         return this;
      }

      public UserConversation.UserConversationBuilder peerUid(final String peerUid) {
         this.peerUid = peerUid;
         return this;
      }

      public UserConversation.UserConversationBuilder type(final String type) {
         this.type = type;
         return this;
      }

      public UserConversation.UserConversationBuilder unreadCount(final int unreadCount) {
         this.unreadCount = unreadCount;
         return this;
      }

      public UserConversation.UserConversationBuilder lastReadSeq(final long lastReadSeq) {
         this.lastReadSeq = lastReadSeq;
         return this;
      }

      public UserConversation.UserConversationBuilder lastSeq(final long lastSeq) {
         this.lastSeq = lastSeq;
         return this;
      }

      public UserConversation.UserConversationBuilder lastMessagePreview(final String lastMessagePreview) {
         this.lastMessagePreview = lastMessagePreview;
         return this;
      }

      public UserConversation.UserConversationBuilder lastMessageSenderUid(final String lastMessageSenderUid) {
         this.lastMessageSenderUid = lastMessageSenderUid;
         return this;
      }

      public UserConversation.UserConversationBuilder lastMessageTime(final long lastMessageTime) {
         this.lastMessageTime = lastMessageTime;
         return this;
      }

      public UserConversation.UserConversationBuilder updatedAt(final long updatedAt) {
         this.updatedAt = updatedAt;
         return this;
      }

      public UserConversation build() {
         return new UserConversation(
            this.uid,
            this.conversationId,
            this.peerUid,
            this.type,
            this.unreadCount,
            this.lastReadSeq,
            this.lastSeq,
            this.lastMessagePreview,
            this.lastMessageSenderUid,
            this.lastMessageTime,
            this.updatedAt
         );
      }

      @Override
      public String toString() {
         return "UserConversation.UserConversationBuilder(uid="
            + this.uid
            + ", conversationId="
            + this.conversationId
            + ", peerUid="
            + this.peerUid
            + ", type="
            + this.type
            + ", unreadCount="
            + this.unreadCount
            + ", lastReadSeq="
            + this.lastReadSeq
            + ", lastSeq="
            + this.lastSeq
            + ", lastMessagePreview="
            + this.lastMessagePreview
            + ", lastMessageSenderUid="
            + this.lastMessageSenderUid
            + ", lastMessageTime="
            + this.lastMessageTime
            + ", updatedAt="
            + this.updatedAt
            + ")";
      }
   }
}
