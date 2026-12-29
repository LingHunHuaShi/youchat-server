package com.zzh.youchatbackend.module.push.entity.vo;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MuteConversationRequest {
   @NotNull(message = "muted is required")
   private Boolean muted;
}
