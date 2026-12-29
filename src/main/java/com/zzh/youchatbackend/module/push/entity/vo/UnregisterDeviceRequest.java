package com.zzh.youchatbackend.module.push.entity.vo;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UnregisterDeviceRequest {
   @NotBlank(message = "provider is required")
   private String provider;

   @NotBlank(message = "token is required")
   private String token;
}
