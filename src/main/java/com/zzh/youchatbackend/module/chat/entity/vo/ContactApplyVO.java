package com.zzh.youchatbackend.module.chat.entity.vo;

import com.zzh.youchatbackend.module.chat.entity.enums.ContactApplyStatusEnum;
import com.zzh.youchatbackend.module.common.entity.vo.UserVO;
import java.time.LocalDateTime;

public class ContactApplyVO {
   private Long applyId;
   private String applicantId;
   private String contactId;
   private ContactApplyStatusEnum status;
   private String applyInfo;
   private LocalDateTime applyTime;
   private UserVO peer;

   public static ContactApplyVO.ContactApplyVOBuilder builder() {
      return new ContactApplyVO.ContactApplyVOBuilder();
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

   public ContactApplyStatusEnum getStatus() {
      return this.status;
   }

   public String getApplyInfo() {
      return this.applyInfo;
   }

   public LocalDateTime getApplyTime() {
      return this.applyTime;
   }

   public UserVO getPeer() {
      return this.peer;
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

   public void setStatus(final ContactApplyStatusEnum status) {
      this.status = status;
   }

   public void setApplyInfo(final String applyInfo) {
      this.applyInfo = applyInfo;
   }

   public void setApplyTime(final LocalDateTime applyTime) {
      this.applyTime = applyTime;
   }

   public void setPeer(final UserVO peer) {
      this.peer = peer;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof ContactApplyVO other)) {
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
                  Object this$status = this.getStatus();
                  Object other$status = other.getStatus();
                  if (this$status == null ? other$status == null : this$status.equals(other$status)) {
                     Object this$applyInfo = this.getApplyInfo();
                     Object other$applyInfo = other.getApplyInfo();
                     if (this$applyInfo == null ? other$applyInfo == null : this$applyInfo.equals(other$applyInfo)) {
                        Object this$applyTime = this.getApplyTime();
                        Object other$applyTime = other.getApplyTime();
                        if (this$applyTime == null ? other$applyTime == null : this$applyTime.equals(other$applyTime)) {
                           Object this$peer = this.getPeer();
                           Object other$peer = other.getPeer();
                           return this$peer == null ? other$peer == null : this$peer.equals(other$peer);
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
      return other instanceof ContactApplyVO;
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
      Object $status = this.getStatus();
      result = result * 59 + ($status == null ? 43 : $status.hashCode());
      Object $applyInfo = this.getApplyInfo();
      result = result * 59 + ($applyInfo == null ? 43 : $applyInfo.hashCode());
      Object $applyTime = this.getApplyTime();
      result = result * 59 + ($applyTime == null ? 43 : $applyTime.hashCode());
      Object $peer = this.getPeer();
      return result * 59 + ($peer == null ? 43 : $peer.hashCode());
   }

   @Override
   public String toString() {
      return "ContactApplyVO(applyId="
         + this.getApplyId()
         + ", applicantId="
         + this.getApplicantId()
         + ", contactId="
         + this.getContactId()
         + ", status="
         + this.getStatus()
         + ", applyInfo="
         + this.getApplyInfo()
         + ", applyTime="
         + this.getApplyTime()
         + ", peer="
         + this.getPeer()
         + ")";
   }

   public ContactApplyVO() {
   }

   public ContactApplyVO(
      final Long applyId,
      final String applicantId,
      final String contactId,
      final ContactApplyStatusEnum status,
      final String applyInfo,
      final LocalDateTime applyTime,
      final UserVO peer
   ) {
      this.applyId = applyId;
      this.applicantId = applicantId;
      this.contactId = contactId;
      this.status = status;
      this.applyInfo = applyInfo;
      this.applyTime = applyTime;
      this.peer = peer;
   }

   public static class ContactApplyVOBuilder {
      private Long applyId;
      private String applicantId;
      private String contactId;
      private ContactApplyStatusEnum status;
      private String applyInfo;
      private LocalDateTime applyTime;
      private UserVO peer;

      ContactApplyVOBuilder() {
      }

      public ContactApplyVO.ContactApplyVOBuilder applyId(final Long applyId) {
         this.applyId = applyId;
         return this;
      }

      public ContactApplyVO.ContactApplyVOBuilder applicantId(final String applicantId) {
         this.applicantId = applicantId;
         return this;
      }

      public ContactApplyVO.ContactApplyVOBuilder contactId(final String contactId) {
         this.contactId = contactId;
         return this;
      }

      public ContactApplyVO.ContactApplyVOBuilder status(final ContactApplyStatusEnum status) {
         this.status = status;
         return this;
      }

      public ContactApplyVO.ContactApplyVOBuilder applyInfo(final String applyInfo) {
         this.applyInfo = applyInfo;
         return this;
      }

      public ContactApplyVO.ContactApplyVOBuilder applyTime(final LocalDateTime applyTime) {
         this.applyTime = applyTime;
         return this;
      }

      public ContactApplyVO.ContactApplyVOBuilder peer(final UserVO peer) {
         this.peer = peer;
         return this;
      }

      public ContactApplyVO build() {
         return new ContactApplyVO(this.applyId, this.applicantId, this.contactId, this.status, this.applyInfo, this.applyTime, this.peer);
      }

      @Override
      public String toString() {
         return "ContactApplyVO.ContactApplyVOBuilder(applyId="
            + this.applyId
            + ", applicantId="
            + this.applicantId
            + ", contactId="
            + this.contactId
            + ", status="
            + this.status
            + ", applyInfo="
            + this.applyInfo
            + ", applyTime="
            + this.applyTime
            + ", peer="
            + this.peer
            + ")";
      }
   }
}
