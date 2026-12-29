package com.zzh.youchatbackend.common.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum GroupStatsEnum {
   NORMAL(0),
   DISBANDED(1),
   BANNED(2);

   @EnumValue
   private final int code;

   private GroupStatsEnum(int code) {
      this.code = code;
   }

   public int getCode() {
      return this.code;
   }
}
