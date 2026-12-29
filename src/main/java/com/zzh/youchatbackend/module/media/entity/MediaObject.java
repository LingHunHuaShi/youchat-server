package com.zzh.youchatbackend.module.media.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MediaObject {
   private String mediaId;
   private String ownerUid;
   /** IMAGE | VOICE | FILE | VIDEO | AVATAR | GROUP_AVATAR */
   private String kind;
   private String fileName;
   private String mimeType;
   private long sizeBytes;
   /** firestore | s3 | local | memory */
   private String storageBackend;
   private String objectKey;
   private String thumbnailKey;
   private Integer width;
   private Integer height;
   private Long durationMs;
   private String sha256;
   /** PENDING | READY */
   private String status;
   private int chunkCount;
   private int thumbChunkCount;
   private long createdAt;
   private Long completedAt;
}
