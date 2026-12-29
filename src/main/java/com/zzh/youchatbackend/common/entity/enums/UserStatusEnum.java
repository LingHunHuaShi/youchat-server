package com.zzh.youchatbackend.common.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum UserStatusEnum {
   ONLINE(0),
   OFFLINE(1),
   BANNED(2);

   @EnumValue
   private final int code;

   private UserStatusEnum(int code) {
      this.code = code;
   }

   public int getCode() {
      return this.code;
   }
}
