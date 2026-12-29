package com.zzh.youchatbackend.common.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zzh.youchatbackend.common.entity.enums.GroupStatsEnum;
import com.zzh.youchatbackend.common.entity.enums.PrivacyLevelEnum;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

@TableName("user_group")
public class Group {
   @TableId(
      value = "gid",
      type = IdType.INPUT
   )
   private String gid;
   @TableField("group_name")
   @NotBlank
   private String groupName;
   @TableField("group_notice")
   private String groupNotice;
   @TableField("owner_uid")
   @NotBlank
   private String ownerUid;
   @TableField("privacy_level")
   private PrivacyLevelEnum privacyLevel;
   @TableField("status")
   private GroupStatsEnum groupStats;
   @TableField("create_time")
   @JsonFormat(
      pattern = "yyyy-MM-dd HH:mm:ss",
      timezone = "GMT+8"
   )
   @DateTimeFormat(
      pattern = "yyyy-MM-dd HH:mm:ss"
   )
   private LocalDateTime createTime;
   @TableField("update_time")
   @JsonFormat(
      pattern = "yyyy-MM-dd HH:mm:ss",
      timezone = "GMT+8"
   )
   @DateTimeFormat(
      pattern = "yyyy-MM-dd HH:mm:ss"
   )
   private LocalDateTime updateTime;

   public static Group.GroupBuilder builder() {
      return new Group.GroupBuilder();
   }

   public String getGid() {
      return this.gid;
   }

   public String getGroupName() {
      return this.groupName;
   }

   public String getGroupNotice() {
      return this.groupNotice;
   }

   public String getOwnerUid() {
      return this.ownerUid;
   }

   public PrivacyLevelEnum getPrivacyLevel() {
      return this.privacyLevel;
   }

   public GroupStatsEnum getGroupStats() {
      return this.groupStats;
   }

   public LocalDateTime getCreateTime() {
      return this.createTime;
   }

   public LocalDateTime getUpdateTime() {
      return this.updateTime;
   }

   public void setGid(final String gid) {
      this.gid = gid;
   }

   public void setGroupName(final String groupName) {
      this.groupName = groupName;
   }

   public void setGroupNotice(final String groupNotice) {
      this.groupNotice = groupNotice;
   }

   public void setOwnerUid(final String ownerUid) {
      this.ownerUid = ownerUid;
   }

   public void setPrivacyLevel(final PrivacyLevelEnum privacyLevel) {
      this.privacyLevel = privacyLevel;
   }

   public void setGroupStats(final GroupStatsEnum groupStats) {
      this.groupStats = groupStats;
   }

   @JsonFormat(
      pattern = "yyyy-MM-dd HH:mm:ss",
      timezone = "GMT+8"
   )
   public void setCreateTime(final LocalDateTime createTime) {
      this.createTime = createTime;
   }

   @JsonFormat(
      pattern = "yyyy-MM-dd HH:mm:ss",
      timezone = "GMT+8"
   )
   public void setUpdateTime(final LocalDateTime updateTime) {
      this.updateTime = updateTime;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof Group other)) {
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
               Object this$groupNotice = this.getGroupNotice();
               Object other$groupNotice = other.getGroupNotice();
               if (this$groupNotice == null ? other$groupNotice == null : this$groupNotice.equals(other$groupNotice)) {
                  Object this$ownerUid = this.getOwnerUid();
                  Object other$ownerUid = other.getOwnerUid();
                  if (this$ownerUid == null ? other$ownerUid == null : this$ownerUid.equals(other$ownerUid)) {
                     Object this$privacyLevel = this.getPrivacyLevel();
                     Object other$privacyLevel = other.getPrivacyLevel();
                     if (this$privacyLevel == null ? other$privacyLevel == null : this$privacyLevel.equals(other$privacyLevel)) {
                        Object this$groupStats = this.getGroupStats();
                        Object other$groupStats = other.getGroupStats();
                        if (this$groupStats == null ? other$groupStats == null : this$groupStats.equals(other$groupStats)) {
                           Object this$createTime = this.getCreateTime();
                           Object other$createTime = other.getCreateTime();
                           if (this$createTime == null ? other$createTime == null : this$createTime.equals(other$createTime)) {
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
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   protected boolean canEqual(final Object other) {
      return other instanceof Group;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $gid = this.getGid();
      result = result * 59 + ($gid == null ? 43 : $gid.hashCode());
      Object $groupName = this.getGroupName();
      result = result * 59 + ($groupName == null ? 43 : $groupName.hashCode());
      Object $groupNotice = this.getGroupNotice();
      result = result * 59 + ($groupNotice == null ? 43 : $groupNotice.hashCode());
      Object $ownerUid = this.getOwnerUid();
      result = result * 59 + ($ownerUid == null ? 43 : $ownerUid.hashCode());
      Object $privacyLevel = this.getPrivacyLevel();
      result = result * 59 + ($privacyLevel == null ? 43 : $privacyLevel.hashCode());
      Object $groupStats = this.getGroupStats();
      result = result * 59 + ($groupStats == null ? 43 : $groupStats.hashCode());
      Object $createTime = this.getCreateTime();
      result = result * 59 + ($createTime == null ? 43 : $createTime.hashCode());
      Object $updateTime = this.getUpdateTime();
      return result * 59 + ($updateTime == null ? 43 : $updateTime.hashCode());
   }

   @Override
   public String toString() {
      return "Group(gid="
         + this.getGid()
         + ", groupName="
         + this.getGroupName()
         + ", groupNotice="
         + this.getGroupNotice()
         + ", ownerUid="
         + this.getOwnerUid()
         + ", privacyLevel="
         + this.getPrivacyLevel()
         + ", groupStats="
         + this.getGroupStats()
         + ", createTime="
         + this.getCreateTime()
         + ", updateTime="
         + this.getUpdateTime()
         + ")";
   }

   public Group() {
   }

   public Group(
      final String gid,
      final String groupName,
      final String groupNotice,
      final String ownerUid,
      final PrivacyLevelEnum privacyLevel,
      final GroupStatsEnum groupStats,
      final LocalDateTime createTime,
      final LocalDateTime updateTime
   ) {
      this.gid = gid;
      this.groupName = groupName;
      this.groupNotice = groupNotice;
      this.ownerUid = ownerUid;
      this.privacyLevel = privacyLevel;
      this.groupStats = groupStats;
      this.createTime = createTime;
      this.updateTime = updateTime;
   }

   public static class GroupBuilder {
      private String gid;
      private String groupName;
      private String groupNotice;
      private String ownerUid;
      private PrivacyLevelEnum privacyLevel;
      private GroupStatsEnum groupStats;
      private LocalDateTime createTime;
      private LocalDateTime updateTime;

      GroupBuilder() {
      }

      public Group.GroupBuilder gid(final String gid) {
         this.gid = gid;
         return this;
      }

      public Group.GroupBuilder groupName(final String groupName) {
         this.groupName = groupName;
         return this;
      }

      public Group.GroupBuilder groupNotice(final String groupNotice) {
         this.groupNotice = groupNotice;
         return this;
      }

      public Group.GroupBuilder ownerUid(final String ownerUid) {
         this.ownerUid = ownerUid;
         return this;
      }

      public Group.GroupBuilder privacyLevel(final PrivacyLevelEnum privacyLevel) {
         this.privacyLevel = privacyLevel;
         return this;
      }

      public Group.GroupBuilder groupStats(final GroupStatsEnum groupStats) {
         this.groupStats = groupStats;
         return this;
      }

      @JsonFormat(
         pattern = "yyyy-MM-dd HH:mm:ss",
         timezone = "GMT+8"
      )
      public Group.GroupBuilder createTime(final LocalDateTime createTime) {
         this.createTime = createTime;
         return this;
      }

      @JsonFormat(
         pattern = "yyyy-MM-dd HH:mm:ss",
         timezone = "GMT+8"
      )
      public Group.GroupBuilder updateTime(final LocalDateTime updateTime) {
         this.updateTime = updateTime;
         return this;
      }

      public Group build() {
         return new Group(this.gid, this.groupName, this.groupNotice, this.ownerUid, this.privacyLevel, this.groupStats, this.createTime, this.updateTime);
      }

      @Override
      public String toString() {
         return "Group.GroupBuilder(gid="
            + this.gid
            + ", groupName="
            + this.groupName
            + ", groupNotice="
            + this.groupNotice
            + ", ownerUid="
            + this.ownerUid
            + ", privacyLevel="
            + this.privacyLevel
            + ", groupStats="
            + this.groupStats
            + ", createTime="
            + this.createTime
            + ", updateTime="
            + this.updateTime
            + ")";
      }
   }
}
