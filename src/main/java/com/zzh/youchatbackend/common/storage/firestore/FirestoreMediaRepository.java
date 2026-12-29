package com.zzh.youchatbackend.common.storage.firestore;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.MediaRepository;
import com.zzh.youchatbackend.module.media.entity.MediaObject;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = {"youchat.storage.type"}, havingValue = "firestore", matchIfMissing = true)
public class FirestoreMediaRepository implements MediaRepository {
   static final String COLLECTION = "media_objects";
   private final Firestore firestore;

   public FirestoreMediaRepository(Firestore firestore) {
      this.firestore = firestore;
   }

   @Override
   public MediaObject save(MediaObject media) {
      try {
         this.firestore.collection(COLLECTION).document(media.getMediaId()).set(toMap(media)).get();
         return media;
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("save", e);
      }
   }

   @Override
   public Optional<MediaObject> findById(String mediaId) {
      if (mediaId == null || mediaId.isBlank()) {
         return Optional.empty();
      }
      try {
         DocumentSnapshot doc = this.firestore.collection(COLLECTION).document(mediaId).get().get();
         return doc.exists() && doc.getData() != null ? Optional.of(toEntity(doc.getData())) : Optional.empty();
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("findById", e);
      }
   }

   @Override
   public MediaObject update(MediaObject media) {
      return this.save(media);
   }

   @Override
   public void delete(String mediaId) {
      try {
         this.firestore.collection(COLLECTION).document(mediaId).delete().get();
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("delete", e);
      }
   }

   private static Map<String, Object> toMap(MediaObject m) {
      Map<String, Object> map = new HashMap<>();
      map.put("mediaId", m.getMediaId());
      map.put("ownerUid", m.getOwnerUid());
      map.put("kind", m.getKind());
      map.put("fileName", m.getFileName());
      map.put("mimeType", m.getMimeType());
      map.put("sizeBytes", m.getSizeBytes());
      map.put("storageBackend", m.getStorageBackend());
      map.put("objectKey", m.getObjectKey());
      map.put("thumbnailKey", m.getThumbnailKey());
      map.put("width", m.getWidth());
      map.put("height", m.getHeight());
      map.put("durationMs", m.getDurationMs());
      map.put("sha256", m.getSha256());
      map.put("status", m.getStatus());
      map.put("chunkCount", m.getChunkCount());
      map.put("thumbChunkCount", m.getThumbChunkCount());
      map.put("createdAt", m.getCreatedAt());
      map.put("completedAt", m.getCompletedAt());
      return map;
   }

   private static MediaObject toEntity(Map<String, Object> data) {
      return MediaObject.builder()
         .mediaId(FirestoreSupport.getString(data, "mediaId"))
         .ownerUid(FirestoreSupport.getString(data, "ownerUid"))
         .kind(FirestoreSupport.getString(data, "kind"))
         .fileName(FirestoreSupport.getString(data, "fileName"))
         .mimeType(FirestoreSupport.getString(data, "mimeType"))
         .sizeBytes(FirestoreSupport.getLong(data, "sizeBytes", 0L))
         .storageBackend(FirestoreSupport.getString(data, "storageBackend"))
         .objectKey(FirestoreSupport.getString(data, "objectKey"))
         .thumbnailKey(FirestoreSupport.getString(data, "thumbnailKey"))
         .width(data.get("width") instanceof Number n ? n.intValue() : null)
         .height(data.get("height") instanceof Number n ? n.intValue() : null)
         .durationMs(data.get("durationMs") instanceof Number n ? n.longValue() : null)
         .sha256(FirestoreSupport.getString(data, "sha256"))
         .status(FirestoreSupport.getString(data, "status"))
         .chunkCount(FirestoreSupport.getInt(data, "chunkCount", 0))
         .thumbChunkCount(FirestoreSupport.getInt(data, "thumbChunkCount", 0))
         .createdAt(FirestoreSupport.getLong(data, "createdAt", 0L))
         .completedAt(data.get("completedAt") instanceof Number n ? n.longValue() : null)
         .build();
   }

   private BusinessException error(String op, Exception e) {
      if (e instanceof InterruptedException) {
         Thread.currentThread().interrupt();
      }
      return new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Firestore error during media " + op, e);
   }
}
