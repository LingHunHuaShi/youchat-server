package com.zzh.youchatbackend.module.media.entity.vo;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PresignMediaRequest {
   /** IMAGE | VOICE | FILE | VIDEO | AVATAR | GROUP_AVATAR */
   @NotBlank(message = "kind is required")
   private String kind;
   @Size(max = 255, message = "fileName is too long")
   private String fileName;
   @Size(max = 128, message = "mimeType is too long")
   private String mimeType;
   @Min(value = 1, message = "sizeBytes must be positive")
   private long sizeBytes;
   private Integer width;
   private Integer height;
   private Long durationMs;
   private boolean hasThumbnail;
}
