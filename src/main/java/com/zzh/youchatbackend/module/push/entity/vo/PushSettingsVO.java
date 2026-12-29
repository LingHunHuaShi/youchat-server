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
public class PushSettingsVO {
   private boolean enabled;
   private boolean showPreview;
   private boolean sound;
   private boolean friendRequest;
   private List<String> mutedConversationIds;
   private long updatedAt;
   private boolean fcmConfigured;
   private boolean apnsConfigured;
   private int registeredDeviceCount;
}
