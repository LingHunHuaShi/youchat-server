package com.zzh.youchatbackend.module.media.store;

import com.google.cloud.firestore.Blob;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.WriteBatch;
import com.zzh.youchatbackend.common.exception.BusinessException;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnExpression("'${youchat.media.storage-type:${youchat.storage.type:firestore}}' == 'firestore'")
public class FirestoreMediaBlobStore implements MediaBlobStore {
   static final String CHUNKS_COLLECTION = "media_chunks";
   private static final int CHUNK_SIZE_BYTES = 512 * 1024; // 512 KiB (under Firestore 1 MiB limit)
   private final Firestore firestore;

   public FirestoreMediaBlobStore(Firestore firestore) {
      this.firestore = firestore;
   }

   @Override
   public String backendName() {
      return "firestore";
   }

   @Override
   public void putObject(String key, byte[] bytes, String contentType) {
      try {
         // Delete any prior chunks for this key before writing
         this.deleteObject(key);
         byte[] data = bytes == null ? new byte[0] : bytes;
         int totalChunks = Math.max(1, (data.length + CHUNK_SIZE_BYTES - 1) / CHUNK_SIZE_BYTES);
         long now = System.currentTimeMillis();
         for (int i = 0; i < totalChunks; i += 10) {
            WriteBatch batch = this.firestore.batch();
            int end = Math.min(i + 10, totalChunks);
            for (int idx = i; idx < end; idx++) {
               int from = idx * CHUNK_SIZE_BYTES;
               int to = Math.min(data.length, from + CHUNK_SIZE_BYTES);
               byte[] slice = data.length == 0 ? new byte[0] : Arrays.copyOfRange(data, from, to);
               Map<String, Object> doc = new HashMap<>();
               doc.put("objectKey", key);
               doc.put("index", idx);
               doc.put("contentType", contentType);
               doc.put("totalChunks", totalChunks);
               doc.put("totalBytes", (long)data.length);
               doc.put("data", Blob.fromBytes(slice));
               doc.put("updatedAt", now);
               DocumentReference ref = this.firestore.collection(CHUNKS_COLLECTION).document(chunkDocId(key, idx));
               batch.set(ref, doc);
            }
            batch.commit().get();
         }
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("putObject", e);
      }
   }

   @Override
   public Optional<byte[]> getObject(String key) {
      try {
         List<QueryDocumentSnapshot> docs = this.firestore.collection(CHUNKS_COLLECTION)
            .whereEqualTo("objectKey", key).get().get().getDocuments();
         if (docs.isEmpty()) {
            return Optional.empty();
         }
         List<QueryDocumentSnapshot> sorted = new ArrayList<>(docs);
         sorted.sort(Comparator.comparingInt(d -> {
            Object idx = d.get("index");
            return idx instanceof Number n ? n.intValue() : 0;
         }));
         ByteArrayOutputStream out = new ByteArrayOutputStream();
         for (QueryDocumentSnapshot doc : sorted) {
            Blob blob = doc.getBlob("data");
            if (blob != null) {
               byte[] chunk = blob.toBytes();
               out.write(chunk, 0, chunk.length);
            }
         }
         return Optional.of(out.toByteArray());
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("getObject", e);
      }
   }

   @Override
   public boolean exists(String key) {
      try {
         DocumentSnapshot snap = this.firestore.collection(CHUNKS_COLLECTION).document(chunkDocId(key, 0)).get().get();
         return snap.exists();
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("exists", e);
      }
   }

   @Override
   public void deleteObject(String key) {
      try {
         List<QueryDocumentSnapshot> docs = this.firestore.collection(CHUNKS_COLLECTION)
            .whereEqualTo("objectKey", key).get().get().getDocuments();
         for (int i = 0; i < docs.size(); i += 400) {
            WriteBatch batch = this.firestore.batch();
            int end = Math.min(i + 400, docs.size());
            for (int j = i; j < end; j++) {
               batch.delete(docs.get(j).getReference());
            }
            batch.commit().get();
         }
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("deleteObject", e);
      }
   }

   private static String chunkDocId(String key, int index) {
      return key.replace("/", "_") + "_" + index;
   }

   private BusinessException error(String op, Exception e) {
      if (e instanceof InterruptedException) {
         Thread.currentThread().interrupt();
      }
      return new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Firestore media error during " + op, e);
   }
}
