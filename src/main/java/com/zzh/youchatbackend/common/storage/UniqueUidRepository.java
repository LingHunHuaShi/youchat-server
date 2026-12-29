package com.zzh.youchatbackend.common.storage;

import com.zzh.youchatbackend.common.entity.po.UniqueUid;
import java.util.Optional;

public interface UniqueUidRepository {
   Optional<UniqueUid> findByEmail(String email);

   void markInUse(String email);
}
