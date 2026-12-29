package com.zzh.youchatbackend.module.chat.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PinConversationRequest {
   private boolean pinned;
}
