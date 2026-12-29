package com.zzh.youchatbackend.module.chat.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum ContactStatusEnum {
   NORMAL(0),
   NOT_FRIEND(1),
   DELETED(2),
   BE_DELETED(3),
   BLACKLISTED(4),
   BE_BLACKLISTED(5);

   @EnumValue
   private final int code;

   private ContactStatusEnum(int code) {
      this.code = code;
   }

   public int getCode() {
      return this.code;
   }
}
