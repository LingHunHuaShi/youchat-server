package com.zzh.youchatbackend.module.chat.entity.po;

import java.util.List;

public class Conversation {
   private String conversationId;
   private String type;
   private List<String> participantIds;
   private long lastSeq;
   private String lastMessagePreview;
   private String lastMessageSenderUid;
   private long lastMessageTime;
   private long createdAt;
   private long updatedAt;

   public static String directConversationId(String uidA, String uidB) {
      return uidA.compareTo(uidB) <= 0 ? "direct_" + uidA + "_" + uidB : "direct_" + uidB + "_" + uidA;
   }

   public static Conversation.ConversationBuilder builder() {
      return new Conversation.ConversationBuilder();
   }

   public String getConversationId() {
      return this.conversationId;
   }

   public String getType() {
      return this.type;
   }

   public List<String> getParticipantIds() {
      return this.participantIds;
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

   public long getCreatedAt() {
      return this.createdAt;
   }

   public long getUpdatedAt() {
      return this.updatedAt;
   }

   public void setConversationId(final String conversationId) {
      this.conversationId = conversationId;
   }

   public void setType(final String type) {
      this.type = type;
   }

   public void setParticipantIds(final List<String> participantIds) {
      this.participantIds = participantIds;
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

   public void setCreatedAt(final long createdAt) {
      this.createdAt = createdAt;
   }

   public void setUpdatedAt(final long updatedAt) {
      this.updatedAt = updatedAt;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof Conversation other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (this.getLastSeq() != other.getLastSeq()) {
         return false;
      } else if (this.getLastMessageTime() != other.getLastMessageTime()) {
         return false;
      } else if (this.getCreatedAt() != other.getCreatedAt()) {
         return false;
      } else if (this.getUpdatedAt() != other.getUpdatedAt()) {
         return false;
      } else {
         Object this$conversationId = this.getConversationId();
         Object other$conversationId = other.getConversationId();
         if (this$conversationId == null ? other$conversationId == null : this$conversationId.equals(other$conversationId)) {
            Object this$type = this.getType();
            Object other$type = other.getType();
            if (this$type == null ? other$type == null : this$type.equals(other$type)) {
               Object this$participantIds = this.getParticipantIds();
               Object other$participantIds = other.getParticipantIds();
               if (this$participantIds == null ? other$participantIds == null : this$participantIds.equals(other$participantIds)) {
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
      }
   }

   protected boolean canEqual(final Object other) {
      return other instanceof Conversation;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      long $lastSeq = this.getLastSeq();
      result = result * 59 + (int)($lastSeq >>> 32 ^ $lastSeq);
      long $lastMessageTime = this.getLastMessageTime();
      result = result * 59 + (int)($lastMessageTime >>> 32 ^ $lastMessageTime);
      long $createdAt = this.getCreatedAt();
      result = result * 59 + (int)($createdAt >>> 32 ^ $createdAt);
      long $updatedAt = this.getUpdatedAt();
      result = result * 59 + (int)($updatedAt >>> 32 ^ $updatedAt);
      Object $conversationId = this.getConversationId();
      result = result * 59 + ($conversationId == null ? 43 : $conversationId.hashCode());
      Object $type = this.getType();
      result = result * 59 + ($type == null ? 43 : $type.hashCode());
      Object $participantIds = this.getParticipantIds();
      result = result * 59 + ($participantIds == null ? 43 : $participantIds.hashCode());
      Object $lastMessagePreview = this.getLastMessagePreview();
      result = result * 59 + ($lastMessagePreview == null ? 43 : $lastMessagePreview.hashCode());
      Object $lastMessageSenderUid = this.getLastMessageSenderUid();
      return result * 59 + ($lastMessageSenderUid == null ? 43 : $lastMessageSenderUid.hashCode());
   }

   @Override
   public String toString() {
      return "Conversation(conversationId="
         + this.getConversationId()
         + ", type="
         + this.getType()
         + ", participantIds="
         + this.getParticipantIds()
         + ", lastSeq="
         + this.getLastSeq()
         + ", lastMessagePreview="
         + this.getLastMessagePreview()
         + ", lastMessageSenderUid="
         + this.getLastMessageSenderUid()
         + ", lastMessageTime="
         + this.getLastMessageTime()
         + ", createdAt="
         + this.getCreatedAt()
         + ", updatedAt="
         + this.getUpdatedAt()
         + ")";
   }

   public Conversation() {
   }

   public Conversation(
      final String conversationId,
      final String type,
      final List<String> participantIds,
      final long lastSeq,
      final String lastMessagePreview,
      final String lastMessageSenderUid,
      final long lastMessageTime,
      final long createdAt,
      final long updatedAt
   ) {
      this.conversationId = conversationId;
      this.type = type;
      this.participantIds = participantIds;
      this.lastSeq = lastSeq;
      this.lastMessagePreview = lastMessagePreview;
      this.lastMessageSenderUid = lastMessageSenderUid;
      this.lastMessageTime = lastMessageTime;
      this.createdAt = createdAt;
      this.updatedAt = updatedAt;
   }

   public static class ConversationBuilder {
      private String conversationId;
      private String type;
      private List<String> participantIds;
      private long lastSeq;
      private String lastMessagePreview;
      private String lastMessageSenderUid;
      private long lastMessageTime;
      private long createdAt;
      private long updatedAt;

      ConversationBuilder() {
      }

      public Conversation.ConversationBuilder conversationId(final String conversationId) {
         this.conversationId = conversationId;
         return this;
      }

      public Conversation.ConversationBuilder type(final String type) {
         this.type = type;
         return this;
      }

      public Conversation.ConversationBuilder participantIds(final List<String> participantIds) {
         this.participantIds = participantIds;
         return this;
      }

      public Conversation.ConversationBuilder lastSeq(final long lastSeq) {
         this.lastSeq = lastSeq;
         return this;
      }

      public Conversation.ConversationBuilder lastMessagePreview(final String lastMessagePreview) {
         this.lastMessagePreview = lastMessagePreview;
         return this;
      }

      public Conversation.ConversationBuilder lastMessageSenderUid(final String lastMessageSenderUid) {
         this.lastMessageSenderUid = lastMessageSenderUid;
         return this;
      }

      public Conversation.ConversationBuilder lastMessageTime(final long lastMessageTime) {
         this.lastMessageTime = lastMessageTime;
         return this;
      }

      public Conversation.ConversationBuilder createdAt(final long createdAt) {
         this.createdAt = createdAt;
         return this;
      }

      public Conversation.ConversationBuilder updatedAt(final long updatedAt) {
         this.updatedAt = updatedAt;
         return this;
      }

      public Conversation build() {
         return new Conversation(
            this.conversationId,
            this.type,
            this.participantIds,
            this.lastSeq,
            this.lastMessagePreview,
            this.lastMessageSenderUid,
            this.lastMessageTime,
            this.createdAt,
            this.updatedAt
         );
      }

      @Override
      public String toString() {
         return "Conversation.ConversationBuilder(conversationId="
            + this.conversationId
            + ", type="
            + this.type
            + ", participantIds="
            + this.participantIds
            + ", lastSeq="
            + this.lastSeq
            + ", lastMessagePreview="
            + this.lastMessagePreview
            + ", lastMessageSenderUid="
            + this.lastMessageSenderUid
            + ", lastMessageTime="
            + this.lastMessageTime
            + ", createdAt="
            + this.createdAt
            + ", updatedAt="
            + this.updatedAt
            + ")";
      }
   }
}
