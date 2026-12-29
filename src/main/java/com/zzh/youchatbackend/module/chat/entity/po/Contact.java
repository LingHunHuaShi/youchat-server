package com.zzh.youchatbackend.module.chat.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zzh.youchatbackend.module.chat.entity.enums.ContactStatusEnum;
import com.zzh.youchatbackend.module.chat.entity.enums.UserContactEnum;
import java.time.LocalDateTime;

@TableName("contact")
public class Contact {
   @TableId(
      value = "uid",
      type = IdType.INPUT
   )
   private String uid;
   @TableField("contact_id")
   private String contactId;
   @TableField("contact_type")
   private UserContactEnum contactType;
   @TableField("create_time")
   private LocalDateTime createTime;
   @TableField("status")
   private ContactStatusEnum status;
   @TableField("update_time")
   private LocalDateTime updateTime;

   public static Contact.ContactBuilder builder() {
      return new Contact.ContactBuilder();
   }

   public String getUid() {
      return this.uid;
   }

   public String getContactId() {
      return this.contactId;
   }

   public UserContactEnum getContactType() {
      return this.contactType;
   }

   public LocalDateTime getCreateTime() {
      return this.createTime;
   }

   public ContactStatusEnum getStatus() {
      return this.status;
   }

   public LocalDateTime getUpdateTime() {
      return this.updateTime;
   }

   public void setUid(final String uid) {
      this.uid = uid;
   }

   public void setContactId(final String contactId) {
      this.contactId = contactId;
   }

   public void setContactType(final UserContactEnum contactType) {
      this.contactType = contactType;
   }

   public void setCreateTime(final LocalDateTime createTime) {
      this.createTime = createTime;
   }

   public void setStatus(final ContactStatusEnum status) {
      this.status = status;
   }

   public void setUpdateTime(final LocalDateTime updateTime) {
      this.updateTime = updateTime;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof Contact other)) {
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
               Object this$contactType = this.getContactType();
               Object other$contactType = other.getContactType();
               if (this$contactType == null ? other$contactType == null : this$contactType.equals(other$contactType)) {
                  Object this$createTime = this.getCreateTime();
                  Object other$createTime = other.getCreateTime();
                  if (this$createTime == null ? other$createTime == null : this$createTime.equals(other$createTime)) {
                     Object this$status = this.getStatus();
                     Object other$status = other.getStatus();
                     if (this$status == null ? other$status == null : this$status.equals(other$status)) {
                        Object this$updateTime = this.getUpdateTime();
                        Object other$updateTime = other.getUpdateTime();
                        return this$updateTime == null ? other$updateTime == null : this$updateTime.equals(other$updateTime);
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
      return other instanceof Contact;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $uid = this.getUid();
      result = result * 59 + ($uid == null ? 43 : $uid.hashCode());
      Object $contactId = this.getContactId();
      result = result * 59 + ($contactId == null ? 43 : $contactId.hashCode());
      Object $contactType = this.getContactType();
      result = result * 59 + ($contactType == null ? 43 : $contactType.hashCode());
      Object $createTime = this.getCreateTime();
      result = result * 59 + ($createTime == null ? 43 : $createTime.hashCode());
      Object $status = this.getStatus();
      result = result * 59 + ($status == null ? 43 : $status.hashCode());
      Object $updateTime = this.getUpdateTime();
      return result * 59 + ($updateTime == null ? 43 : $updateTime.hashCode());
   }

   @Override
   public String toString() {
      return "Contact(uid="
         + this.getUid()
         + ", contactId="
         + this.getContactId()
         + ", contactType="
         + this.getContactType()
         + ", createTime="
         + this.getCreateTime()
         + ", status="
         + this.getStatus()
         + ", updateTime="
         + this.getUpdateTime()
         + ")";
   }

   public Contact() {
   }

   public Contact(
      final String uid,
      final String contactId,
      final UserContactEnum contactType,
      final LocalDateTime createTime,
      final ContactStatusEnum status,
      final LocalDateTime updateTime
   ) {
      this.uid = uid;
      this.contactId = contactId;
      this.contactType = contactType;
      this.createTime = createTime;
      this.status = status;
      this.updateTime = updateTime;
   }

   public static class ContactBuilder {
      private String uid;
      private String contactId;
      private UserContactEnum contactType;
      private LocalDateTime createTime;
      private ContactStatusEnum status;
      private LocalDateTime updateTime;

      ContactBuilder() {
      }

      public Contact.ContactBuilder uid(final String uid) {
         this.uid = uid;
         return this;
      }

      public Contact.ContactBuilder contactId(final String contactId) {
         this.contactId = contactId;
         return this;
      }

      public Contact.ContactBuilder contactType(final UserContactEnum contactType) {
         this.contactType = contactType;
         return this;
      }

      public Contact.ContactBuilder createTime(final LocalDateTime createTime) {
         this.createTime = createTime;
         return this;
      }

      public Contact.ContactBuilder status(final ContactStatusEnum status) {
         this.status = status;
         return this;
      }

      public Contact.ContactBuilder updateTime(final LocalDateTime updateTime) {
         this.updateTime = updateTime;
         return this;
      }

      public Contact build() {
         return new Contact(this.uid, this.contactId, this.contactType, this.createTime, this.status, this.updateTime);
      }

      @Override
      public String toString() {
         return "Contact.ContactBuilder(uid="
            + this.uid
            + ", contactId="
            + this.contactId
            + ", contactType="
            + this.contactType
            + ", createTime="
            + this.createTime
            + ", status="
            + this.status
            + ", updateTime="
            + this.updateTime
            + ")";
      }
   }
}
