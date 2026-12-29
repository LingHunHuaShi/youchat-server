package com.zzh.youchatbackend.module.push.entity.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterDeviceRequest {
   @NotBlank(message = "platform is required")
   private String platform;

   @NotBlank(message = "provider is required")
   private String provider;

   @NotBlank(message = "token is required")
   @Size(max = 4096, message = "token exceeds max length")
   private String token;

   private String apnsEnvironment;
   private String appVersion;
   private String locale;
}
