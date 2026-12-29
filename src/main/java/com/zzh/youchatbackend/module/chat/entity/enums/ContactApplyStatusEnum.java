package com.zzh.youchatbackend.module.chat.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum ContactApplyStatusEnum {
   NOT_OPERATED(0),
   ACCEPTED(1),
   REJECTED(2),
   REJECTED_AND_BLACKLISTED(3);

   @EnumValue
   private final int code;

   private ContactApplyStatusEnum(int code) {
      this.code = code;
   }

   public int getCode() {
      return this.code;
   }
}
