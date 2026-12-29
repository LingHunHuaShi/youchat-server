package com.zzh.youchatbackend.common.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zzh.youchatbackend.common.entity.enums.UniqueUidStatusEnum;

@TableName("unique_uid")
public class UniqueUid {
   @TableId(
      type = IdType.AUTO
   )
   private Long id;
   private String uid;
   private String email;
   private UniqueUidStatusEnum status;

   public Long getId() {
      return this.id;
   }

   public String getUid() {
      return this.uid;
   }

   public String getEmail() {
      return this.email;
   }

   public UniqueUidStatusEnum getStatus() {
      return this.status;
   }

   public void setId(final Long id) {
      this.id = id;
   }

   public void setUid(final String uid) {
      this.uid = uid;
   }

   public void setEmail(final String email) {
      this.email = email;
   }

   public void setStatus(final UniqueUidStatusEnum status) {
      this.status = status;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof UniqueUid other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$id = this.getId();
         Object other$id = other.getId();
         if (this$id == null ? other$id == null : this$id.equals(other$id)) {
            Object this$uid = this.getUid();
            Object other$uid = other.getUid();
            if (this$uid == null ? other$uid == null : this$uid.equals(other$uid)) {
               Object this$email = this.getEmail();
               Object other$email = other.getEmail();
               if (this$email == null ? other$email == null : this$email.equals(other$email)) {
                  Object this$status = this.getStatus();
                  Object other$status = other.getStatus();
                  return this$status == null ? other$status == null : this$status.equals(other$status);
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
      return other instanceof UniqueUid;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $id = this.getId();
      result = result * 59 + ($id == null ? 43 : $id.hashCode());
      Object $uid = this.getUid();
      result = result * 59 + ($uid == null ? 43 : $uid.hashCode());
      Object $email = this.getEmail();
      result = result * 59 + ($email == null ? 43 : $email.hashCode());
      Object $status = this.getStatus();
      return result * 59 + ($status == null ? 43 : $status.hashCode());
   }

   @Override
   public String toString() {
      return "UniqueUid(id=" + this.getId() + ", uid=" + this.getUid() + ", email=" + this.getEmail() + ", status=" + this.getStatus() + ")";
   }
}
