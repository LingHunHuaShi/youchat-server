package com.zzh.youchatbackend.module.media.service;

import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.MediaRepository;
import com.zzh.youchatbackend.module.media.entity.MediaObject;
import com.zzh.youchatbackend.module.media.entity.vo.MediaObjectVO;
import com.zzh.youchatbackend.module.media.entity.vo.PresignMediaRequest;
import com.zzh.youchatbackend.module.media.entity.vo.PresignUploadVO;
import com.zzh.youchatbackend.module.media.store.MediaBlobStore;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class MediaService {
   private static final Set<String> ALLOWED_KINDS = Set.of("IMAGE", "VOICE", "FILE", "VIDEO", "AVATAR", "GROUP_AVATAR");
   private static final long UPLOAD_TTL_SECONDS = 900L;     // 15 min
   private static final long DOWNLOAD_TTL_SECONDS = 86400L; // 24 h (signed) / refreshed on meta

   private final MediaRepository mediaRepository;
   private final MediaBlobStore blobStore;
   private final MediaSigningUtils signingUtils;
   private final long maxSizeBytes;

   public MediaService(
      MediaRepository mediaRepository,
      MediaBlobStore blobStore,
      MediaSigningUtils signingUtils,
      @Value("${youchat.media.max-size-bytes:12582912}") long maxSizeBytes
   ) {
      this.mediaRepository = mediaRepository;
      this.blobStore = blobStore;
      this.signingUtils = signingUtils;
      this.maxSizeBytes = Math.max(1024L * 1024L, maxSizeBytes);
   }

   public String activeBackendName() {
      return this.blobStore.backendName();
   }

   public PresignUploadVO presign(String ownerUid, PresignMediaRequest req, String apiBaseUrl) {
      String kind = req.getKind() == null ? "" : req.getKind().trim().toUpperCase(Locale.ROOT);
      if (!ALLOWED_KINDS.contains(kind)) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Unsupported media kind: " + req.getKind());
      }
      if (req.getSizeBytes() <= 0 || req.getSizeBytes() > this.maxSizeBytes) {
         throw new BusinessException(HttpStatus.PAYLOAD_TOO_LARGE, "Media file exceeds limit (" + this.maxSizeBytes + " bytes)");
      }
      String mimeType = sanitizeMime(req.getMimeType(), kind);
      String fileName = sanitizeFileName(req.getFileName(), kind, mimeType);
      String mediaId = UUID.randomUUID().toString().replace("-", "");
      String objectKey = "media/" + kind.toLowerCase(Locale.ROOT) + "/" + mediaId + "/data";
      String thumbKey = (req.isHasThumbnail() || isImageKind(kind)) ? "media/" + kind.toLowerCase(Locale.ROOT) + "/" + mediaId + "/thumb" : null;
      long nowMs = System.currentTimeMillis();
      long expiresAtSec = (nowMs / 1000L) + UPLOAD_TTL_SECONDS;

      MediaObject entity = MediaObject.builder()
         .mediaId(mediaId)
         .ownerUid(ownerUid)
         .kind(kind)
         .fileName(fileName)
         .mimeType(mimeType)
         .sizeBytes(req.getSizeBytes())
         .storageBackend(this.blobStore.backendName())
         .objectKey(objectKey)
         .thumbnailKey(thumbKey)
         .width(req.getWidth())
         .height(req.getHeight())
         .durationMs(req.getDurationMs())
         .status("PENDING")
         .createdAt(nowMs)
         .build();
      this.mediaRepository.save(entity);

      boolean directS3 = this.blobStore.supportsDirectObjectStorageUrls();
      String uploadUrl;
      String thumbUploadUrl = null;
      Map<String, String> uploadHeaders = Map.of("Content-Type", mimeType);
      Map<String, String> thumbHeaders = null;

      if (directS3) {
         uploadUrl = this.blobStore.presignPutUrl(objectKey, mimeType, UPLOAD_TTL_SECONDS);
         if (thumbKey != null && req.isHasThumbnail()) {
            thumbUploadUrl = this.blobStore.presignPutUrl(thumbKey, "image/jpeg", UPLOAD_TTL_SECONDS);
            thumbHeaders = Map.of("Content-Type", "image/jpeg");
         }
      } else {
         String sig = this.signingUtils.signUpload(mediaId, "data", expiresAtSec);
         uploadUrl = apiBaseUrl + "/media/direct-upload/" + mediaId + "?variant=data&exp=" + expiresAtSec + "&sig=" + sig;
         if (thumbKey != null && req.isHasThumbnail()) {
            String tSig = this.signingUtils.signUpload(mediaId, "thumb", expiresAtSec);
            thumbUploadUrl = apiBaseUrl + "/media/direct-upload/" + mediaId + "?variant=thumb&exp=" + expiresAtSec + "&sig=" + tSig;
            thumbHeaders = Map.of("Content-Type", "image/jpeg");
         }
      }

      return PresignUploadVO.builder()
         .mediaId(mediaId)
         .uploadMethod("PUT")
         .uploadUrl(uploadUrl)
         .uploadHeaders(uploadHeaders)
         .thumbnailUploadUrl(thumbUploadUrl)
         .thumbnailUploadHeaders(thumbHeaders)
         .downloadUrl(this.buildDownloadUrl(entity, apiBaseUrl, false))
         .thumbnailUrl(thumbKey != null ? this.buildDownloadUrl(entity, apiBaseUrl, true) : null)
         .directToObjectStorage(directS3)
         .expiresAt(expiresAtSec * 1000L)
         .build();
   }

   public void handleDirectUpload(String mediaId, String variantRaw, long exp, String sig, byte[] bytes, String contentType) {
      String variant = "thumb".equalsIgnoreCase(variantRaw) ? "thumb" : "data";
      if (!this.signingUtils.verifyUpload(mediaId, variant, exp, sig)) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "Invalid or expired upload signature");
      }
      MediaObject media = this.mediaRepository.findById(mediaId)
         .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Media object not found"));
      if (bytes == null || bytes.length == 0) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Empty upload payload");
      }
      if (bytes.length > this.maxSizeBytes) {
         throw new BusinessException(HttpStatus.PAYLOAD_TOO_LARGE, "Uploaded media exceeds size limit");
      }
      String key = "thumb".equals(variant) ? media.getThumbnailKey() : media.getObjectKey();
      if (key == null) {
         key = "media/" + media.getKind().toLowerCase(Locale.ROOT) + "/" + mediaId + "/" + variant;
         if ("thumb".equals(variant)) {
            media.setThumbnailKey(key);
         } else {
            media.setObjectKey(key);
         }
         this.mediaRepository.update(media);
      }
      String effectiveType = (contentType != null && !contentType.isBlank()) ? contentType : ("thumb".equals(variant) ? "image/jpeg" : media.getMimeType());
      this.blobStore.putObject(key, bytes, effectiveType);
      if ("data".equals(variant)) {
         media.setSizeBytes(bytes.length);
         this.mediaRepository.update(media);
      }
   }

   public MediaObjectVO complete(String ownerUid, String mediaId, String apiBaseUrl) {
      MediaObject media = this.mediaRepository.findById(mediaId)
         .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Media object not found"));
      if (!ownerUid.equals(media.getOwnerUid())) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "Not owner of this media object");
      }
      if (!this.blobStore.exists(media.getObjectKey())) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Media bytes have not been uploaded yet");
      }
      if (isImageKind(media.getKind())) {
         boolean thumbMissing = media.getThumbnailKey() == null || !this.blobStore.exists(media.getThumbnailKey());
         if (thumbMissing) {
            Optional<byte[]> original = this.blobStore.getObject(media.getObjectKey());
            if (original.isPresent()) {
               MediaThumbnailer.ThumbnailResult thumb = MediaThumbnailer.generateThumbnail(original.get(), 360);
               if (thumb != null) {
                  String tKey = media.getThumbnailKey() != null ? media.getThumbnailKey()
                     : "media/" + media.getKind().toLowerCase(Locale.ROOT) + "/" + mediaId + "/thumb";
                  this.blobStore.putObject(tKey, thumb.bytes(), "image/jpeg");
                  media.setThumbnailKey(tKey);
                  if (media.getWidth() == null || media.getWidth() <= 0) {
                     media.setWidth(thumb.originalWidth());
                  }
                  if (media.getHeight() == null || media.getHeight() <= 0) {
                     media.setHeight(thumb.originalHeight());
                  }
               }
            }
         }
      }
      media.setStatus("READY");
      media.setCompletedAt(System.currentTimeMillis());
      this.mediaRepository.update(media);
      return this.toVO(media, apiBaseUrl);
   }

   public MediaObject requireReady(String mediaId) {
      MediaObject media = this.mediaRepository.findById(mediaId)
         .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Media object not found"));
      if (!"READY".equals(media.getStatus())) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Media upload is not completed yet");
      }
      return media;
   }

   public MediaObjectVO getMeta(String mediaId, String apiBaseUrl) {
      MediaObject media = this.mediaRepository.findById(mediaId)
         .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Media object not found"));
      return this.toVO(media, apiBaseUrl);
   }

   public record DownloadData(byte[] bytes, String mimeType, String fileName, boolean isFileAttachment) {
   }

   public DownloadData download(String mediaId, boolean thumbnail, Long exp, String sig, boolean authenticated) {
      String variant = thumbnail ? "thumb" : "data";
      if (!authenticated) {
         if (exp == null || !this.signingUtils.verifyDownload(mediaId, variant, exp, sig)) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Invalid or missing download authorization");
         }
      }
      MediaObject media = this.mediaRepository.findById(mediaId)
         .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Media object not found"));
      String key = (thumbnail && media.getThumbnailKey() != null) ? media.getThumbnailKey() : media.getObjectKey();
      Optional<byte[]> data = this.blobStore.getObject(key);
      if (data.isEmpty() && thumbnail) {
         data = this.blobStore.getObject(media.getObjectKey());
         thumbnail = false;
      }
      byte[] bytes = data.orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Media bytes not found"));
      String mime = thumbnail ? "image/jpeg" : (media.getMimeType() == null ? "application/octet-stream" : media.getMimeType());
      boolean asAttachment = !thumbnail && "FILE".equalsIgnoreCase(media.getKind());
      return new DownloadData(bytes, mime, media.getFileName(), asAttachment);
   }

   public MediaObjectVO toVO(MediaObject m, String apiBaseUrl) {
      return MediaObjectVO.builder()
         .mediaId(m.getMediaId())
         .kind(m.getKind())
         .fileName(m.getFileName())
         .mimeType(m.getMimeType())
         .sizeBytes(m.getSizeBytes())
         .storageBackend(m.getStorageBackend())
         .width(m.getWidth())
         .height(m.getHeight())
         .durationMs(m.getDurationMs())
         .status(m.getStatus())
         .downloadUrl(this.buildDownloadUrl(m, apiBaseUrl, false))
         .thumbnailUrl(m.getThumbnailKey() != null ? this.buildDownloadUrl(m, apiBaseUrl, true) : null)
         .build();
   }

   public String buildDownloadUrl(MediaObject m, String apiBaseUrl, boolean thumbnail) {
      if (this.blobStore.supportsDirectObjectStorageUrls()) {
         String key = thumbnail ? m.getThumbnailKey() : m.getObjectKey();
         if (key != null) {
            return this.blobStore.presignGetUrl(key, DOWNLOAD_TTL_SECONDS);
         }
      }
      String base = (apiBaseUrl == null || apiBaseUrl.isBlank()) ? "/api" : apiBaseUrl;
      String variant = thumbnail ? "thumb" : "data";
      // Use a long-lived HMAC signature (10 years) for avatars/messages stored in Firestore so cached URLs stay valid
      long expSec = (System.currentTimeMillis() / 1000L) + 315_360_000L;
      String sig = this.signingUtils.signDownload(m.getMediaId(), variant, expSec);
      return base + "/media/" + m.getMediaId() + "?variant=" + variant + "&exp=" + expSec + "&sig=" + sig;
   }

   private static boolean isImageKind(String kind) {
      return "IMAGE".equals(kind) || "AVATAR".equals(kind) || "GROUP_AVATAR".equals(kind);
   }

   private static String sanitizeMime(String raw, String kind) {
      if (raw != null && !raw.isBlank()) {
         return raw.trim();
      }
      return switch (kind) {
         case "IMAGE", "AVATAR", "GROUP_AVATAR" -> "image/jpeg";
         case "VOICE" -> "audio/mp4";
         case "VIDEO" -> "video/mp4";
         default -> "application/octet-stream";
      };
   }

   private static String sanitizeFileName(String raw, String kind, String mimeType) {
      if (raw != null && !raw.isBlank()) {
         return raw.trim().replaceAll("[\\\\/\\r\\n\"]", "_");
      }
      return switch (kind) {
         case "IMAGE", "AVATAR", "GROUP_AVATAR" -> mimeType.contains("png") ? "image.png" : "image.jpg";
         case "VOICE" -> "voice.m4a";
         case "VIDEO" -> "video.mp4";
         default -> "file.bin";
      };
   }
}
