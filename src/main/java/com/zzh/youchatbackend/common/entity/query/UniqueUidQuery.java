package com.zzh.youchatbackend.common.entity.query;


public class UniqueUidQuery {
   private String uid;
   private String uidFuzzy;
   private String email;
   private String emailFuzzy;
   private Integer status;

   UniqueUidQuery(final String uid, final String uidFuzzy, final String email, final String emailFuzzy, final Integer status) {
      this.uid = uid;
      this.uidFuzzy = uidFuzzy;
      this.email = email;
      this.emailFuzzy = emailFuzzy;
      this.status = status;
   }

   public static UniqueUidQuery.UniqueUidQueryBuilder builder() {
      return new UniqueUidQuery.UniqueUidQueryBuilder();
   }

   public String getUid() {
      return this.uid;
   }

   public String getUidFuzzy() {
      return this.uidFuzzy;
   }

   public String getEmail() {
      return this.email;
   }

   public String getEmailFuzzy() {
      return this.emailFuzzy;
   }

   public Integer getStatus() {
      return this.status;
   }

   public void setUid(final String uid) {
      this.uid = uid;
   }

   public void setUidFuzzy(final String uidFuzzy) {
      this.uidFuzzy = uidFuzzy;
   }

   public void setEmail(final String email) {
      this.email = email;
   }

   public void setEmailFuzzy(final String emailFuzzy) {
      this.emailFuzzy = emailFuzzy;
   }

   public void setStatus(final Integer status) {
      this.status = status;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof UniqueUidQuery other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$status = this.getStatus();
         Object other$status = other.getStatus();
         if (this$status == null ? other$status == null : this$status.equals(other$status)) {
            Object this$uid = this.getUid();
            Object other$uid = other.getUid();
            if (this$uid == null ? other$uid == null : this$uid.equals(other$uid)) {
               Object this$uidFuzzy = this.getUidFuzzy();
               Object other$uidFuzzy = other.getUidFuzzy();
               if (this$uidFuzzy == null ? other$uidFuzzy == null : this$uidFuzzy.equals(other$uidFuzzy)) {
                  Object this$email = this.getEmail();
                  Object other$email = other.getEmail();
                  if (this$email == null ? other$email == null : this$email.equals(other$email)) {
                     Object this$emailFuzzy = this.getEmailFuzzy();
                     Object other$emailFuzzy = other.getEmailFuzzy();
                     return this$emailFuzzy == null ? other$emailFuzzy == null : this$emailFuzzy.equals(other$emailFuzzy);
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
      return other instanceof UniqueUidQuery;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $status = this.getStatus();
      result = result * 59 + ($status == null ? 43 : $status.hashCode());
      Object $uid = this.getUid();
      result = result * 59 + ($uid == null ? 43 : $uid.hashCode());
      Object $uidFuzzy = this.getUidFuzzy();
      result = result * 59 + ($uidFuzzy == null ? 43 : $uidFuzzy.hashCode());
      Object $email = this.getEmail();
      result = result * 59 + ($email == null ? 43 : $email.hashCode());
      Object $emailFuzzy = this.getEmailFuzzy();
      return result * 59 + ($emailFuzzy == null ? 43 : $emailFuzzy.hashCode());
   }

   @Override
   public String toString() {
      return "UniqueUidQuery(uid="
         + this.getUid()
         + ", uidFuzzy="
         + this.getUidFuzzy()
         + ", email="
         + this.getEmail()
         + ", emailFuzzy="
         + this.getEmailFuzzy()
         + ", status="
         + this.getStatus()
         + ")";
   }

   public static class UniqueUidQueryBuilder {
      private String uid;
      private String uidFuzzy;
      private String email;
      private String emailFuzzy;
      private Integer status;

      UniqueUidQueryBuilder() {
      }

      public UniqueUidQuery.UniqueUidQueryBuilder uid(final String uid) {
         this.uid = uid;
         return this;
      }

      public UniqueUidQuery.UniqueUidQueryBuilder uidFuzzy(final String uidFuzzy) {
         this.uidFuzzy = uidFuzzy;
         return this;
      }

      public UniqueUidQuery.UniqueUidQueryBuilder email(final String email) {
         this.email = email;
         return this;
      }

      public UniqueUidQuery.UniqueUidQueryBuilder emailFuzzy(final String emailFuzzy) {
         this.emailFuzzy = emailFuzzy;
         return this;
      }

      public UniqueUidQuery.UniqueUidQueryBuilder status(final Integer status) {
         this.status = status;
         return this;
      }

      public UniqueUidQuery build() {
         return new UniqueUidQuery(this.uid, this.uidFuzzy, this.email, this.emailFuzzy, this.status);
      }

      @Override
      public String toString() {
         return "UniqueUidQuery.UniqueUidQueryBuilder(uid="
            + this.uid
            + ", uidFuzzy="
            + this.uidFuzzy
            + ", email="
            + this.email
            + ", emailFuzzy="
            + this.emailFuzzy
            + ", status="
            + this.status
            + ")";
      }
   }
}
