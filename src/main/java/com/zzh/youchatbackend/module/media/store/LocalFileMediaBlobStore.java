package com.zzh.youchatbackend.module.media.store;

import com.zzh.youchatbackend.common.exception.BusinessException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnExpression("'${youchat.media.storage-type:${youchat.storage.type:firestore}}' == 'local' || '${youchat.media.storage-type:${youchat.storage.type:firestore}}' == 'mysql'")
public class LocalFileMediaBlobStore implements MediaBlobStore {
   private final Path baseDir;

   public LocalFileMediaBlobStore(@Value("${project.folder:/tmp/youchat}") String projectFolder) {
      this.baseDir = Path.of(projectFolder, "media").toAbsolutePath().normalize();
   }

   @Override
   public String backendName() {
      return "local";
   }

   @Override
   public void putObject(String key, byte[] bytes, String contentType) {
      try {
         Path target = this.resolveSafe(key);
         Files.createDirectories(target.getParent());
         Files.write(target, bytes == null ? new byte[0] : bytes);
      } catch (IOException e) {
         throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to write local media file", e);
      }
   }

   @Override
   public Optional<byte[]> getObject(String key) {
      try {
         Path target = this.resolveSafe(key);
         if (!Files.exists(target)) {
            return Optional.empty();
         }
         return Optional.of(Files.readAllBytes(target));
      } catch (IOException e) {
         throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to read local media file", e);
      }
   }

   @Override
   public boolean exists(String key) {
      return Files.exists(this.resolveSafe(key));
   }

   @Override
   public void deleteObject(String key) {
      try {
         Files.deleteIfExists(this.resolveSafe(key));
      } catch (IOException ignored) {
      }
   }

   private Path resolveSafe(String key) {
      String clean = key.replace("\\", "/").replace("..", "");
      Path resolved = this.baseDir.resolve(clean).normalize();
      if (!resolved.startsWith(this.baseDir)) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Invalid media key");
      }
      return resolved;
   }
}
