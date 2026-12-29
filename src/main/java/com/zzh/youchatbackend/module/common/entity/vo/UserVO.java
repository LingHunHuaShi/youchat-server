package com.zzh.youchatbackend.module.common.entity.vo;

import com.zzh.youchatbackend.common.entity.enums.GenderEnum;
import com.zzh.youchatbackend.common.entity.enums.PrivacyLevelEnum;
import com.zzh.youchatbackend.common.entity.enums.UserStatusEnum;
import com.zzh.youchatbackend.common.entity.po.User;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserVO {
   private String uid;
   private String nickName;
   private String email;
   private PrivacyLevelEnum privacyLevel;
   private GenderEnum gender;
   private String introduction;
   private UserStatusEnum status;
   private boolean online;
   private String areaName;
   private String areaCode;
   private LocalDateTime lastLoginTime;
   private Long lastLogoutTime;
   private String avatarUrl;

   public static UserVO of(User user) {
      return of(user, false);
   }

   public static UserVO of(User user, boolean online) {
      return user == null
         ? null
         : builder()
            .uid(user.getUid())
            .nickName(user.getNickName())
            .email(user.getEmail())
            .privacyLevel(user.getPrivacyLevel())
            .gender(user.getGender())
            .introduction(user.getIntroduction())
            .status(online ? UserStatusEnum.ONLINE : (user.getStatus() == UserStatusEnum.BANNED ? UserStatusEnum.BANNED : UserStatusEnum.OFFLINE))
            .online(online)
            .areaName(user.getAreaName())
            .areaCode(user.getAreaCode())
            .lastLoginTime(user.getLastLoginTime())
            .lastLogoutTime(user.getLastLogoutTime())
            .avatarUrl(user.getAvatarUrl())
            .build();
   }
}
