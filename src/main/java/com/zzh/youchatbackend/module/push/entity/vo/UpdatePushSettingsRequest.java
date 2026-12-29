package com.zzh.youchatbackend.module.push.entity.vo;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePushSettingsRequest {
   private Boolean enabled;
   private Boolean showPreview;
   private Boolean sound;
   private Boolean friendRequest;
   private List<String> mutedConversationIds;
}
