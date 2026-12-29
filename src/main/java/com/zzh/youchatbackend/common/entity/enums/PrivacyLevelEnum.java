package com.zzh.youchatbackend.common.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum PrivacyLevelEnum {
   LEVEL_0(0),
   LEVEL_1(1),
   LEVEL_2(2);

   @EnumValue
   private final int code;

   private PrivacyLevelEnum(int code) {
      this.code = code;
   }

   public int getCode() {
      return this.code;
   }
}
