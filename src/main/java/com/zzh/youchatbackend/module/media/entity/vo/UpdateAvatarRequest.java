package com.zzh.youchatbackend.module.media.entity.vo;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAvatarRequest {
   @Size(max = 64, message = "mediaId is too long")
   private String mediaId;
   @Size(max = 1024, message = "avatarUrl is too long")
   private String avatarUrl;
}
