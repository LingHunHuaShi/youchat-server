package com.zzh.youchatbackend.common.storage;

import java.util.function.Supplier;

public interface SystemConfigRepository {
   RsaKeyPairRecord getOrCreateRsaKeyPair(Supplier<RsaKeyPairRecord> generator);
}
