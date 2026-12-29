package com.zzh.youchatbackend.module.chat.entity.vo;

import com.zzh.youchatbackend.module.common.entity.vo.UserVO;

public class ConversationVO {
   private String conversationId;
   private String type;
   private String peerUid;
   private UserVO peer;
   private int unreadCount;
   private long lastReadSeq;
   private long lastSeq;
   private String lastMessagePreview;
   private String lastMessageSenderUid;
   private long lastMessageTime;

   public static ConversationVO.ConversationVOBuilder builder() {
      return new ConversationVO.ConversationVOBuilder();
   }

   public String getConversationId() {
      return this.conversationId;
   }

   public String getType() {
      return this.type;
   }

   public String getPeerUid() {
      return this.peerUid;
   }

   public UserVO getPeer() {
      return this.peer;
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

   public void setConversationId(final String conversationId) {
      this.conversationId = conversationId;
   }

   public void setType(final String type) {
      this.type = type;
   }

   public void setPeerUid(final String peerUid) {
      this.peerUid = peerUid;
   }

   public void setPeer(final UserVO peer) {
      this.peer = peer;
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

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof ConversationVO other)) {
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
      } else {
         Object this$conversationId = this.getConversationId();
         Object other$conversationId = other.getConversationId();
         if (this$conversationId == null ? other$conversationId == null : this$conversationId.equals(other$conversationId)) {
            Object this$type = this.getType();
            Object other$type = other.getType();
            if (this$type == null ? other$type == null : this$type.equals(other$type)) {
               Object this$peerUid = this.getPeerUid();
               Object other$peerUid = other.getPeerUid();
               if (this$peerUid == null ? other$peerUid == null : this$peerUid.equals(other$peerUid)) {
                  Object this$peer = this.getPeer();
                  Object other$peer = other.getPeer();
                  if (this$peer == null ? other$peer == null : this$peer.equals(other$peer)) {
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
      return other instanceof ConversationVO;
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
      Object $conversationId = this.getConversationId();
      result = result * 59 + ($conversationId == null ? 43 : $conversationId.hashCode());
      Object $type = this.getType();
      result = result * 59 + ($type == null ? 43 : $type.hashCode());
      Object $peerUid = this.getPeerUid();
      result = result * 59 + ($peerUid == null ? 43 : $peerUid.hashCode());
      Object $peer = this.getPeer();
      result = result * 59 + ($peer == null ? 43 : $peer.hashCode());
      Object $lastMessagePreview = this.getLastMessagePreview();
      result = result * 59 + ($lastMessagePreview == null ? 43 : $lastMessagePreview.hashCode());
      Object $lastMessageSenderUid = this.getLastMessageSenderUid();
      return result * 59 + ($lastMessageSenderUid == null ? 43 : $lastMessageSenderUid.hashCode());
   }

   @Override
   public String toString() {
      return "ConversationVO(conversationId="
         + this.getConversationId()
         + ", type="
         + this.getType()
         + ", peerUid="
         + this.getPeerUid()
         + ", peer="
         + this.getPeer()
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
         + ")";
   }

   public ConversationVO() {
   }

   public ConversationVO(
      final String conversationId,
      final String type,
      final String peerUid,
      final UserVO peer,
      final int unreadCount,
      final long lastReadSeq,
      final long lastSeq,
      final String lastMessagePreview,
      final String lastMessageSenderUid,
      final long lastMessageTime
   ) {
      this.conversationId = conversationId;
      this.type = type;
      this.peerUid = peerUid;
      this.peer = peer;
      this.unreadCount = unreadCount;
      this.lastReadSeq = lastReadSeq;
      this.lastSeq = lastSeq;
      this.lastMessagePreview = lastMessagePreview;
      this.lastMessageSenderUid = lastMessageSenderUid;
      this.lastMessageTime = lastMessageTime;
   }

   public static class ConversationVOBuilder {
      private String conversationId;
      private String type;
      private String peerUid;
      private UserVO peer;
      private int unreadCount;
      private long lastReadSeq;
      private long lastSeq;
      private String lastMessagePreview;
      private String lastMessageSenderUid;
      private long lastMessageTime;

      ConversationVOBuilder() {
      }

      public ConversationVO.ConversationVOBuilder conversationId(final String conversationId) {
         this.conversationId = conversationId;
         return this;
      }

      public ConversationVO.ConversationVOBuilder type(final String type) {
         this.type = type;
         return this;
      }

      public ConversationVO.ConversationVOBuilder peerUid(final String peerUid) {
         this.peerUid = peerUid;
         return this;
      }

      public ConversationVO.ConversationVOBuilder peer(final UserVO peer) {
         this.peer = peer;
         return this;
      }

      public ConversationVO.ConversationVOBuilder unreadCount(final int unreadCount) {
         this.unreadCount = unreadCount;
         return this;
      }

      public ConversationVO.ConversationVOBuilder lastReadSeq(final long lastReadSeq) {
         this.lastReadSeq = lastReadSeq;
         return this;
      }

      public ConversationVO.ConversationVOBuilder lastSeq(final long lastSeq) {
         this.lastSeq = lastSeq;
         return this;
      }

      public ConversationVO.ConversationVOBuilder lastMessagePreview(final String lastMessagePreview) {
         this.lastMessagePreview = lastMessagePreview;
         return this;
      }

      public ConversationVO.ConversationVOBuilder lastMessageSenderUid(final String lastMessageSenderUid) {
         this.lastMessageSenderUid = lastMessageSenderUid;
         return this;
      }

      public ConversationVO.ConversationVOBuilder lastMessageTime(final long lastMessageTime) {
         this.lastMessageTime = lastMessageTime;
         return this;
      }

      public ConversationVO build() {
         return new ConversationVO(
            this.conversationId,
            this.type,
            this.peerUid,
            this.peer,
            this.unreadCount,
            this.lastReadSeq,
            this.lastSeq,
            this.lastMessagePreview,
            this.lastMessageSenderUid,
            this.lastMessageTime
         );
      }

      @Override
      public String toString() {
         return "ConversationVO.ConversationVOBuilder(conversationId="
            + this.conversationId
            + ", type="
            + this.type
            + ", peerUid="
            + this.peerUid
            + ", peer="
            + this.peer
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
            + ")";
      }
   }
}
