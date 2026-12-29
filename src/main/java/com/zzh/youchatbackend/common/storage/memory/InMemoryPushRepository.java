package com.zzh.youchatbackend.common.storage.memory;

import com.zzh.youchatbackend.common.storage.PushRepository;
import com.zzh.youchatbackend.module.push.entity.PushDevice;
import com.zzh.youchatbackend.module.push.entity.PushSettings;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(
   name = {"youchat.storage.type"},
   havingValue = "memory"
)
public class InMemoryPushRepository implements PushRepository {
   private final ConcurrentHashMap<String, PushDevice> devices = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<String, PushSettings> settings = new ConcurrentHashMap<>();

   @Override
   public void upsertDevice(PushDevice device) {
      this.devices.put(device.getDeviceKey(), device);
   }

   @Override
   public Optional<PushDevice> findDevice(String deviceKey) {
      return Optional.ofNullable(this.devices.get(deviceKey));
   }

   @Override
   public void deleteDevice(String deviceKey) {
      this.devices.remove(deviceKey);
   }

   @Override
   public List<PushDevice> listDevices(String uid) {
      return this.devices.values().stream().filter(d -> uid.equals(d.getUid())).toList();
   }

   @Override
   public Optional<PushSettings> findSettings(String uid) {
      return Optional.ofNullable(this.settings.get(uid)).map(InMemoryPushRepository::copy);
   }

   @Override
   public PushSettings saveSettings(PushSettings s) {
      this.settings.put(s.getUid(), copy(s));
      return s;
   }

   private static PushSettings copy(PushSettings s) {
      return PushSettings.builder()
         .uid(s.getUid())
         .enabled(s.isEnabled())
         .showPreview(s.isShowPreview())
         .sound(s.isSound())
         .friendRequest(s.isFriendRequest())
         .mutedConversationIds(s.getMutedConversationIds() == null ? new ArrayList<>() : new ArrayList<>(s.getMutedConversationIds()))
         .updatedAt(s.getUpdatedAt())
         .build();
   }
}
