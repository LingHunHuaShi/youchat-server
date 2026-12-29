package com.zzh.youchatbackend.common.storage;

import com.zzh.youchatbackend.module.push.entity.PushDevice;
import com.zzh.youchatbackend.module.push.entity.PushSettings;
import java.util.List;
import java.util.Optional;

public interface PushRepository {
   void upsertDevice(PushDevice device);

   Optional<PushDevice> findDevice(String deviceKey);

   void deleteDevice(String deviceKey);

   List<PushDevice> listDevices(String uid);

   Optional<PushSettings> findSettings(String uid);

   PushSettings saveSettings(PushSettings settings);
}
