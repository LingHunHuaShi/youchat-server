package com.zzh.youchatbackend.module.media.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MediaObjectVO {
   private String mediaId;
   private String kind;
   private String fileName;
   private String mimeType;
   private long sizeBytes;
   private String storageBackend;
   private Integer width;
   private Integer height;
   private Long durationMs;
   private String status;
   private String downloadUrl;
   private String thumbnailUrl;
}
