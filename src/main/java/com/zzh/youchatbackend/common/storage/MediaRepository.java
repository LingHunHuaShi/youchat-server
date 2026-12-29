package com.zzh.youchatbackend.common.storage;

import com.zzh.youchatbackend.module.media.entity.MediaObject;
import java.util.Optional;

public interface MediaRepository {
   MediaObject save(MediaObject media);

   Optional<MediaObject> findById(String mediaId);

   MediaObject update(MediaObject media);

   void delete(String mediaId);
}
