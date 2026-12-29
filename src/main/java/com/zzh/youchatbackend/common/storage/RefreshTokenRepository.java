package com.zzh.youchatbackend.common.storage;

import java.util.Optional;

public interface RefreshTokenRepository {
   void save(RefreshTokenRecord record);

   Optional<RefreshTokenRecord> findByTokenHash(String tokenHash);

   void markRotated(String tokenHash, long rotatedAt);

   void revoke(String tokenHash);

   void revokeAllForUser(String uid);

   void revokeAllForUserExcept(String uid, String excludeTokenHash);
}
