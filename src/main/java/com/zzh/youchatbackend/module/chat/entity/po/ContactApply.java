package com.zzh.youchatbackend.module.chat.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zzh.youchatbackend.module.chat.entity.enums.ContactApplyStatusEnum;
import com.zzh.youchatbackend.module.chat.entity.enums.UserContactEnum;
import java.time.LocalDateTime;

@TableName("contact_apply")
public class ContactApply {
   @TableId(
      value = "apply_id",
      type = IdType.AUTO
   )
   private Long applyId;
   @TableField("applicant_id")
   private String applicantId;
   @TableField("contact_id")
   private String contactId;
   @TableField("contact_type")
   private UserContactEnum contactType;
   @TableField("apply_time")
   private LocalDateTime applyTime;
   @TableField("status")
   private ContactApplyStatusEnum status;
   @TableField("operator_id")
   private String operatorId;
   @TableField("apply_info")
   private String applyInfo;

   public static ContactApply.ContactApplyBuilder builder() {
      return new ContactApply.ContactApplyBuilder();
   }

   public Long getApplyId() {
      return this.applyId;
   }

   public String getApplicantId() {
      return this.applicantId;
   }

   public String getContactId() {
      return this.contactId;
   }

   public UserContactEnum getContactType() {
      return this.contactType;
   }

   public LocalDateTime getApplyTime() {
      return this.applyTime;
   }

   public ContactApplyStatusEnum getStatus() {
      return this.status;
   }

   public String getOperatorId() {
      return this.operatorId;
   }

   public String getApplyInfo() {
      return this.applyInfo;
   }

   public void setApplyId(final Long applyId) {
      this.applyId = applyId;
   }

   public void setApplicantId(final String applicantId) {
      this.applicantId = applicantId;
   }

   public void setContactId(final String contactId) {
      this.contactId = contactId;
   }

   public void setContactType(final UserContactEnum contactType) {
      this.contactType = contactType;
   }

   public void setApplyTime(final LocalDateTime applyTime) {
      this.applyTime = applyTime;
   }

   public void setStatus(final ContactApplyStatusEnum status) {
      this.status = status;
   }

   public void setOperatorId(final String operatorId) {
      this.operatorId = operatorId;
   }

   public void setApplyInfo(final String applyInfo) {
      this.applyInfo = applyInfo;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof ContactApply other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$applyId = this.getApplyId();
         Object other$applyId = other.getApplyId();
         if (this$applyId == null ? other$applyId == null : this$applyId.equals(other$applyId)) {
            Object this$applicantId = this.getApplicantId();
            Object other$applicantId = other.getApplicantId();
            if (this$applicantId == null ? other$applicantId == null : this$applicantId.equals(other$applicantId)) {
               Object this$contactId = this.getContactId();
               Object other$contactId = other.getContactId();
               if (this$contactId == null ? other$contactId == null : this$contactId.equals(other$contactId)) {
                  Object this$contactType = this.getContactType();
                  Object other$contactType = other.getContactType();
                  if (this$contactType == null ? other$contactType == null : this$contactType.equals(other$contactType)) {
                     Object this$applyTime = this.getApplyTime();
                     Object other$applyTime = other.getApplyTime();
                     if (this$applyTime == null ? other$applyTime == null : this$applyTime.equals(other$applyTime)) {
                        Object this$status = this.getStatus();
                        Object other$status = other.getStatus();
                        if (this$status == null ? other$status == null : this$status.equals(other$status)) {
                           Object this$operatorId = this.getOperatorId();
                           Object other$operatorId = other.getOperatorId();
                           if (this$operatorId == null ? other$operatorId == null : this$operatorId.equals(other$operatorId)) {
                              Object this$applyInfo = this.getApplyInfo();
                              Object other$applyInfo = other.getApplyInfo();
                              return this$applyInfo == null ? other$applyInfo == null : this$applyInfo.equals(other$applyInfo);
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
         } else {
            return false;
         }
      }
   }

   protected boolean canEqual(final Object other) {
      return other instanceof ContactApply;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $applyId = this.getApplyId();
      result = result * 59 + ($applyId == null ? 43 : $applyId.hashCode());
      Object $applicantId = this.getApplicantId();
      result = result * 59 + ($applicantId == null ? 43 : $applicantId.hashCode());
      Object $contactId = this.getContactId();
      result = result * 59 + ($contactId == null ? 43 : $contactId.hashCode());
      Object $contactType = this.getContactType();
      result = result * 59 + ($contactType == null ? 43 : $contactType.hashCode());
      Object $applyTime = this.getApplyTime();
      result = result * 59 + ($applyTime == null ? 43 : $applyTime.hashCode());
      Object $status = this.getStatus();
      result = result * 59 + ($status == null ? 43 : $status.hashCode());
      Object $operatorId = this.getOperatorId();
      result = result * 59 + ($operatorId == null ? 43 : $operatorId.hashCode());
      Object $applyInfo = this.getApplyInfo();
      return result * 59 + ($applyInfo == null ? 43 : $applyInfo.hashCode());
   }

   @Override
   public String toString() {
      return "ContactApply(applyId="
         + this.getApplyId()
         + ", applicantId="
         + this.getApplicantId()
         + ", contactId="
         + this.getContactId()
         + ", contactType="
         + this.getContactType()
         + ", applyTime="
         + this.getApplyTime()
         + ", status="
         + this.getStatus()
         + ", operatorId="
         + this.getOperatorId()
         + ", applyInfo="
         + this.getApplyInfo()
         + ")";
   }

   public ContactApply() {
   }

   public ContactApply(
      final Long applyId,
      final String applicantId,
      final String contactId,
      final UserContactEnum contactType,
      final LocalDateTime applyTime,
      final ContactApplyStatusEnum status,
      final String operatorId,
      final String applyInfo
   ) {
      this.applyId = applyId;
      this.applicantId = applicantId;
      this.contactId = contactId;
      this.contactType = contactType;
      this.applyTime = applyTime;
      this.status = status;
      this.operatorId = operatorId;
      this.applyInfo = applyInfo;
   }

   public static class ContactApplyBuilder {
      private Long applyId;
      private String applicantId;
      private String contactId;
      private UserContactEnum contactType;
      private LocalDateTime applyTime;
      private ContactApplyStatusEnum status;
      private String operatorId;
      private String applyInfo;

      ContactApplyBuilder() {
      }

      public ContactApply.ContactApplyBuilder applyId(final Long applyId) {
         this.applyId = applyId;
         return this;
      }

      public ContactApply.ContactApplyBuilder applicantId(final String applicantId) {
         this.applicantId = applicantId;
         return this;
      }

      public ContactApply.ContactApplyBuilder contactId(final String contactId) {
         this.contactId = contactId;
         return this;
      }

      public ContactApply.ContactApplyBuilder contactType(final UserContactEnum contactType) {
         this.contactType = contactType;
         return this;
      }

      public ContactApply.ContactApplyBuilder applyTime(final LocalDateTime applyTime) {
         this.applyTime = applyTime;
         return this;
      }

      public ContactApply.ContactApplyBuilder status(final ContactApplyStatusEnum status) {
         this.status = status;
         return this;
      }

      public ContactApply.ContactApplyBuilder operatorId(final String operatorId) {
         this.operatorId = operatorId;
         return this;
      }

      public ContactApply.ContactApplyBuilder applyInfo(final String applyInfo) {
         this.applyInfo = applyInfo;
         return this;
      }

      public ContactApply build() {
         return new ContactApply(this.applyId, this.applicantId, this.contactId, this.contactType, this.applyTime, this.status, this.operatorId, this.applyInfo);
      }

      @Override
      public String toString() {
         return "ContactApply.ContactApplyBuilder(applyId="
            + this.applyId
            + ", applicantId="
            + this.applicantId
            + ", contactId="
            + this.contactId
            + ", contactType="
            + this.contactType
            + ", applyTime="
            + this.applyTime
            + ", status="
            + this.status
            + ", operatorId="
            + this.operatorId
            + ", applyInfo="
            + this.applyInfo
            + ")";
      }
   }
}
