package com.zzh.youchatbackend.module.media.entity.vo;

import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PresignUploadVO {
   private String mediaId;
   private String uploadMethod;
   private String uploadUrl;
   private Map<String, String> uploadHeaders;
   private String thumbnailUploadUrl;
   private Map<String, String> thumbnailUploadHeaders;
   private String downloadUrl;
   private String thumbnailUrl;
   private boolean directToObjectStorage;
   private long expiresAt;
}
