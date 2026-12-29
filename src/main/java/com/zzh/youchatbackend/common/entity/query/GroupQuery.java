package com.zzh.youchatbackend.common.entity.query;


public class GroupQuery {
   private String gid;
   private String groupName;
   private String ownerUid;

   GroupQuery(final String gid, final String groupName, final String ownerUid) {
      this.gid = gid;
      this.groupName = groupName;
      this.ownerUid = ownerUid;
   }

   public static GroupQuery.GroupQueryBuilder builder() {
      return new GroupQuery.GroupQueryBuilder();
   }

   public String getGid() {
      return this.gid;
   }

   public String getGroupName() {
      return this.groupName;
   }

   public String getOwnerUid() {
      return this.ownerUid;
   }

   public void setGid(final String gid) {
      this.gid = gid;
   }

   public void setGroupName(final String groupName) {
      this.groupName = groupName;
   }

   public void setOwnerUid(final String ownerUid) {
      this.ownerUid = ownerUid;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof GroupQuery other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$gid = this.getGid();
         Object other$gid = other.getGid();
         if (this$gid == null ? other$gid == null : this$gid.equals(other$gid)) {
            Object this$groupName = this.getGroupName();
            Object other$groupName = other.getGroupName();
            if (this$groupName == null ? other$groupName == null : this$groupName.equals(other$groupName)) {
               Object this$ownerUid = this.getOwnerUid();
               Object other$ownerUid = other.getOwnerUid();
               return this$ownerUid == null ? other$ownerUid == null : this$ownerUid.equals(other$ownerUid);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   protected boolean canEqual(final Object other) {
      return other instanceof GroupQuery;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $gid = this.getGid();
      result = result * 59 + ($gid == null ? 43 : $gid.hashCode());
      Object $groupName = this.getGroupName();
      result = result * 59 + ($groupName == null ? 43 : $groupName.hashCode());
      Object $ownerUid = this.getOwnerUid();
      return result * 59 + ($ownerUid == null ? 43 : $ownerUid.hashCode());
   }

   @Override
   public String toString() {
      return "GroupQuery(gid=" + this.getGid() + ", groupName=" + this.getGroupName() + ", ownerUid=" + this.getOwnerUid() + ")";
   }

   public static class GroupQueryBuilder {
      private String gid;
      private String groupName;
      private String ownerUid;

      GroupQueryBuilder() {
      }

      public GroupQuery.GroupQueryBuilder gid(final String gid) {
         this.gid = gid;
         return this;
      }

      public GroupQuery.GroupQueryBuilder groupName(final String groupName) {
         this.groupName = groupName;
         return this;
      }

      public GroupQuery.GroupQueryBuilder ownerUid(final String ownerUid) {
         this.ownerUid = ownerUid;
         return this;
      }

      public GroupQuery build() {
         return new GroupQuery(this.gid, this.groupName, this.ownerUid);
      }

      @Override
      public String toString() {
         return "GroupQuery.GroupQueryBuilder(gid=" + this.gid + ", groupName=" + this.groupName + ", ownerUid=" + this.ownerUid + ")";
      }
   }
}
