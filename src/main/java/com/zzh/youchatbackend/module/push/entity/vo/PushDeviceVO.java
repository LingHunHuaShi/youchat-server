package com.zzh.youchatbackend.module.push.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PushDeviceVO {
   private String deviceKey;
   private String platform;
   private String provider;
   private String apnsEnvironment;
   private long updatedAt;
   private boolean fcmConfigured;
   private boolean apnsConfigured;
}
