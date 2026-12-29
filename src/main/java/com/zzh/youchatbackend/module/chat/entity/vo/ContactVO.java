package com.zzh.youchatbackend.module.chat.entity.vo;

import com.zzh.youchatbackend.module.common.entity.vo.UserVO;

public class ContactVO {
   private String uid;
   private String contactId;
   private String status;
   private String conversationId;
   private UserVO user;

   public static ContactVO.ContactVOBuilder builder() {
      return new ContactVO.ContactVOBuilder();
   }

   public String getUid() {
      return this.uid;
   }

   public String getContactId() {
      return this.contactId;
   }

   public String getStatus() {
      return this.status;
   }

   public String getConversationId() {
      return this.conversationId;
   }

   public UserVO getUser() {
      return this.user;
   }

   public void setUid(final String uid) {
      this.uid = uid;
   }

   public void setContactId(final String contactId) {
      this.contactId = contactId;
   }

   public void setStatus(final String status) {
      this.status = status;
   }

   public void setConversationId(final String conversationId) {
      this.conversationId = conversationId;
   }

   public void setUser(final UserVO user) {
      this.user = user;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof ContactVO other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$uid = this.getUid();
         Object other$uid = other.getUid();
         if (this$uid == null ? other$uid == null : this$uid.equals(other$uid)) {
            Object this$contactId = this.getContactId();
            Object other$contactId = other.getContactId();
            if (this$contactId == null ? other$contactId == null : this$contactId.equals(other$contactId)) {
               Object this$status = this.getStatus();
               Object other$status = other.getStatus();
               if (this$status == null ? other$status == null : this$status.equals(other$status)) {
                  Object this$conversationId = this.getConversationId();
                  Object other$conversationId = other.getConversationId();
                  if (this$conversationId == null ? other$conversationId == null : this$conversationId.equals(other$conversationId)) {
                     Object this$user = this.getUser();
                     Object other$user = other.getUser();
                     return this$user == null ? other$user == null : this$user.equals(other$user);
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
      return other instanceof ContactVO;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $uid = this.getUid();
      result = result * 59 + ($uid == null ? 43 : $uid.hashCode());
      Object $contactId = this.getContactId();
      result = result * 59 + ($contactId == null ? 43 : $contactId.hashCode());
      Object $status = this.getStatus();
      result = result * 59 + ($status == null ? 43 : $status.hashCode());
      Object $conversationId = this.getConversationId();
      result = result * 59 + ($conversationId == null ? 43 : $conversationId.hashCode());
      Object $user = this.getUser();
      return result * 59 + ($user == null ? 43 : $user.hashCode());
   }

   @Override
   public String toString() {
      return "ContactVO(uid="
         + this.getUid()
         + ", contactId="
         + this.getContactId()
         + ", status="
         + this.getStatus()
         + ", conversationId="
         + this.getConversationId()
         + ", user="
         + this.getUser()
         + ")";
   }

   public ContactVO() {
   }

   public ContactVO(final String uid, final String contactId, final String status, final String conversationId, final UserVO user) {
      this.uid = uid;
      this.contactId = contactId;
      this.status = status;
      this.conversationId = conversationId;
      this.user = user;
   }

   public static class ContactVOBuilder {
      private String uid;
      private String contactId;
      private String status;
      private String conversationId;
      private UserVO user;

      ContactVOBuilder() {
      }

      public ContactVO.ContactVOBuilder uid(final String uid) {
         this.uid = uid;
         return this;
      }

      public ContactVO.ContactVOBuilder contactId(final String contactId) {
         this.contactId = contactId;
         return this;
      }

      public ContactVO.ContactVOBuilder status(final String status) {
         this.status = status;
         return this;
      }

      public ContactVO.ContactVOBuilder conversationId(final String conversationId) {
         this.conversationId = conversationId;
         return this;
      }

      public ContactVO.ContactVOBuilder user(final UserVO user) {
         this.user = user;
         return this;
      }

      public ContactVO build() {
         return new ContactVO(this.uid, this.contactId, this.status, this.conversationId, this.user);
      }

      @Override
      public String toString() {
         return "ContactVO.ContactVOBuilder(uid="
            + this.uid
            + ", contactId="
            + this.contactId
            + ", status="
            + this.status
            + ", conversationId="
            + this.conversationId
            + ", user="
            + this.user
            + ")";
      }
   }
}
