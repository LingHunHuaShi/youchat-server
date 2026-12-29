package com.zzh.youchatbackend.module.push.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A push-capable device registered by a logged-in user.
 *
 * <p>{@code deviceKey} is {@code sha256(provider + ":" + token)} so that the same physical token is
 * stored only once; if another account logs in on the same device, the record is re-bound to the new uid.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PushDevice {
   private String deviceKey;
   private String uid;
   /** ANDROID | IOS */
   private String platform;
   /** FCM | APNS */
   private String provider;
   private String token;
   /** APNs only: sandbox | production */
   private String apnsEnvironment;
   private String appVersion;
   private String locale;
   private long createdAt;
   private long updatedAt;
}
