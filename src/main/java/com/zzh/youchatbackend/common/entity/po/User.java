package com.zzh.youchatbackend.common.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zzh.youchatbackend.common.entity.enums.GenderEnum;
import com.zzh.youchatbackend.common.entity.enums.PrivacyLevelEnum;
import com.zzh.youchatbackend.common.entity.enums.UserStatusEnum;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("user")
public class User {
   @TableId(value = "uid", type = IdType.INPUT)
   private String uid;
   @TableField("email")
   private String email;
   @TableField("nick_name")
   private String nickName;
   @TableField("privacy_level")
   private PrivacyLevelEnum privacyLevel;
   @TableField("gender")
   private GenderEnum gender;
   @TableField("password")
   private String password;
   @TableField("introduction")
   private String introduction;
   @TableField("status")
   private UserStatusEnum status;
   @TableField("create_time")
   @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
   @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
   private LocalDateTime createTime;
   @TableField("last_login_time")
   @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
   @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
   private LocalDateTime lastLoginTime;
   @TableField("last_logout_time")
   private Long lastLogoutTime;
   @TableField("area_name")
   private String areaName;
   @TableField("area_code")
   private String areaCode;
   @TableField("avatar_url")
   private String avatarUrl;
   @TableField("avatar_media_id")
   private String avatarMediaId;
}
