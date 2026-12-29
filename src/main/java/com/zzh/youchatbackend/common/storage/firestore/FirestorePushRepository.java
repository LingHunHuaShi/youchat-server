package com.zzh.youchatbackend.common.storage.firestore;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.PushRepository;
import com.zzh.youchatbackend.module.push.entity.PushDevice;
import com.zzh.youchatbackend.module.push.entity.PushSettings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

/**
 * Collections:
 * <ul>
 *   <li>{@code push_devices/{deviceKey}}: uid, platform, provider, token, apnsEnvironment, appVersion, locale, createdAt, updatedAt</li>
 *   <li>{@code push_settings/{uid}}: enabled, showPreview, sound, friendRequest, mutedConversationIds, updatedAt</li>
 * </ul>
 * Both are server-only (covered by the deny-all firestore.rules).
 */
@Repository
@ConditionalOnProperty(
   name = {"youchat.storage.type"},
   havingValue = "firestore",
   matchIfMissing = true
)
public class FirestorePushRepository implements PushRepository {
   static final String DEVICES = "push_devices";
   static final String SETTINGS = "push_settings";
   private final Firestore firestore;

   public FirestorePushRepository(Firestore firestore) {
      this.firestore = firestore;
   }

   @Override
   public void upsertDevice(PushDevice d) {
      Map<String, Object> map = new HashMap<>();
      map.put("deviceKey", d.getDeviceKey());
      map.put("uid", d.getUid());
      map.put("platform", d.getPlatform());
      map.put("provider", d.getProvider());
      map.put("token", d.getToken());
      map.put("apnsEnvironment", d.getApnsEnvironment());
      map.put("appVersion", d.getAppVersion());
      map.put("locale", d.getLocale());
      map.put("createdAt", d.getCreatedAt());
      map.put("updatedAt", d.getUpdatedAt());
      this.await(this.firestore.collection(DEVICES).document(d.getDeviceKey()).set(map));
   }

   @Override
   public Optional<PushDevice> findDevice(String deviceKey) {
      DocumentSnapshot snap = this.await(this.firestore.collection(DEVICES).document(deviceKey).get());
      return snap.exists() && snap.getData() != null ? Optional.of(toDevice(snap.getData())) : Optional.empty();
   }

   @Override
   public void deleteDevice(String deviceKey) {
      this.await(this.firestore.collection(DEVICES).document(deviceKey).delete());
   }

   @Override
   public List<PushDevice> listDevices(String uid) {
      List<PushDevice> result = new ArrayList<>();
      for (QueryDocumentSnapshot doc : this.await(this.firestore.collection(DEVICES).whereEqualTo("uid", uid).limit(20).get()).getDocuments()) {
         result.add(toDevice(doc.getData()));
      }
      return result;
   }

   @Override
   public Optional<PushSettings> findSettings(String uid) {
      DocumentSnapshot snap = this.await(this.firestore.collection(SETTINGS).document(FirestoreSupport.safeDocId(uid)).get());
      if (!snap.exists() || snap.getData() == null) {
         return Optional.empty();
      }
      Map<String, Object> d = snap.getData();
      List<String> muted = new ArrayList<>();
      if (d.get("mutedConversationIds") instanceof List<?> list) {
         for (Object o : list) {
            if (o != null) {
               muted.add(o.toString());
            }
         }
      }
      return Optional.of(
         PushSettings.builder()
            .uid(uid)
            .enabled(FirestoreSupport.getBoolean(d, "enabled", true))
            .showPreview(FirestoreSupport.getBoolean(d, "showPreview", true))
            .sound(FirestoreSupport.getBoolean(d, "sound", true))
            .friendRequest(FirestoreSupport.getBoolean(d, "friendRequest", true))
            .mutedConversationIds(muted)
            .updatedAt(FirestoreSupport.getLong(d, "updatedAt", 0L))
            .build()
      );
   }

   @Override
   public PushSettings saveSettings(PushSettings s) {
      Map<String, Object> map = new HashMap<>();
      map.put("uid", s.getUid());
      map.put("enabled", s.isEnabled());
      map.put("showPreview", s.isShowPreview());
      map.put("sound", s.isSound());
      map.put("friendRequest", s.isFriendRequest());
      map.put("mutedConversationIds", s.getMutedConversationIds() == null ? List.of() : s.getMutedConversationIds());
      map.put("updatedAt", s.getUpdatedAt());
      this.await(this.firestore.collection(SETTINGS).document(FirestoreSupport.safeDocId(s.getUid())).set(map));
      return s;
   }

   private static PushDevice toDevice(Map<String, Object> d) {
      return PushDevice.builder()
         .deviceKey(FirestoreSupport.getString(d, "deviceKey"))
         .uid(FirestoreSupport.getString(d, "uid"))
         .platform(FirestoreSupport.getString(d, "platform"))
         .provider(FirestoreSupport.getString(d, "provider"))
         .token(FirestoreSupport.getString(d, "token"))
         .apnsEnvironment(FirestoreSupport.getString(d, "apnsEnvironment"))
         .appVersion(FirestoreSupport.getString(d, "appVersion"))
         .locale(FirestoreSupport.getString(d, "locale"))
         .createdAt(FirestoreSupport.getLong(d, "createdAt", 0L))
         .updatedAt(FirestoreSupport.getLong(d, "updatedAt", 0L))
         .build();
   }

   private <T> T await(com.google.api.core.ApiFuture<T> future) {
      try {
         return future.get();
      } catch (ExecutionException | InterruptedException e) {
         if (e instanceof InterruptedException) {
            Thread.currentThread().interrupt();
         }
         throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Firestore error in push repository", e);
      }
   }
}
