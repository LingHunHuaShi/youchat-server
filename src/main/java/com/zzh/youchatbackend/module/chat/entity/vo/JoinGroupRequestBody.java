package com.zzh.youchatbackend.module.chat.entity.vo;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JoinGroupRequestBody {
   @Size(max = 200, message = "reason is too long")
   private String reason;
}
