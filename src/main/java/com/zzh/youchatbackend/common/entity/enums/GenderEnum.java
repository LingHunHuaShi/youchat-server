package com.zzh.youchatbackend.common.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum GenderEnum {
   MALE(0),
   FEMALE(1),
   UNKNOWN(2);

   @EnumValue
   private final int code;

   private GenderEnum(int code) {
      this.code = code;
   }

   public int getCode() {
      return this.code;
   }
}
