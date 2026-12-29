package com.zzh.youchatbackend.module.push.entity.vo;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PushTestResultVO {
   private int deviceCount;
   private int sentCount;
   private int failedCount;
   private int notConfiguredCount;
   private List<String> details;
}
