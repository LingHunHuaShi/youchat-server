package com.zzh.youchatbackend.module.chat.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum UserContactEnum {
   USER(0, "U", "User"),
   GROUP(1, "G", "Group");

   @EnumValue
   private final Integer code;
   private final String prefix;
   private final String name;

   private UserContactEnum(Integer code, String prefix, String name) {
      this.code = code;
      this.prefix = prefix;
      this.name = name;
   }

   public static UserContactEnum getByName(String name) {
      if (name == null) {
         return null;
      } else {
         try {
            return valueOf(name.toUpperCase());
         } catch (IllegalArgumentException var2) {
            return null;
         }
      }
   }

   public static UserContactEnum getByCode(Integer code) {
      if (code == null) {
         return null;
      } else {
         for (UserContactEnum userContactEnum : values()) {
            if (userContactEnum.getCode().equals(code)) {
               return userContactEnum;
            }
         }

         return null;
      }
   }

   public static UserContactEnum getByPrefix(String prefix) {
      if (prefix != null && !prefix.isEmpty()) {
         prefix = prefix.substring(0, 1).toUpperCase();

         for (UserContactEnum userContactEnum : values()) {
            if (userContactEnum.getPrefix().equals(prefix)) {
               return userContactEnum;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public Integer getCode() {
      return this.code;
   }

   public String getPrefix() {
      return this.prefix;
   }

   public String getName() {
      return this.name;
   }
}
