package com.zzh.youchatbackend.common.storage;

import java.util.Optional;

public interface RefreshTokenRepository {
   void save(RefreshTokenRecord record);

   Optional<RefreshTokenRecord> findByTokenHash(String tokenHash);

   void revoke(String tokenHash);

   void revokeAllForUser(String uid);
}
