package com.zzh.youchatbackend.common.storage.mysql;

import com.zzh.youchatbackend.common.storage.PushRepository;
import com.zzh.youchatbackend.module.push.entity.PushDevice;
import com.zzh.youchatbackend.module.push.entity.PushSettings;
import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(
   name = {"youchat.storage.type"},
   havingValue = "mysql"
)
public class MySqlPushRepository implements PushRepository {
   private final JdbcTemplate jdbc;

   private static final RowMapper<PushDevice> DEVICE_MAPPER = (rs, i) -> PushDevice.builder()
      .deviceKey(rs.getString("device_key"))
      .uid(rs.getString("uid"))
      .platform(rs.getString("platform"))
      .provider(rs.getString("provider"))
      .token(rs.getString("token"))
      .apnsEnvironment(rs.getString("apns_environment"))
      .appVersion(rs.getString("app_version"))
      .locale(rs.getString("locale"))
      .createdAt(rs.getLong("created_at"))
      .updatedAt(rs.getLong("updated_at"))
      .build();

   public MySqlPushRepository(JdbcTemplate jdbc) {
      this.jdbc = jdbc;
   }

   @PostConstruct
   void ensureTables() {
      this.jdbc.execute(
         "CREATE TABLE IF NOT EXISTS `push_device` (`device_key` VARCHAR(64) NOT NULL, `uid` VARCHAR(32) NOT NULL, `platform` VARCHAR(16) NOT NULL, `provider` VARCHAR(16) NOT NULL, `token` VARCHAR(4096) NOT NULL, `apns_environment` VARCHAR(16) NULL, `app_version` VARCHAR(32) NULL, `locale` VARCHAR(32) NULL, `created_at` BIGINT NOT NULL, `updated_at` BIGINT NOT NULL, PRIMARY KEY (`device_key`), KEY `idx_push_device_uid` (`uid`)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci"
      );
      this.jdbc.execute(
         "CREATE TABLE IF NOT EXISTS `push_settings` (`uid` VARCHAR(32) NOT NULL, `enabled` TINYINT(1) NOT NULL DEFAULT 1, `show_preview` TINYINT(1) NOT NULL DEFAULT 1, `sound` TINYINT(1) NOT NULL DEFAULT 1, `friend_request` TINYINT(1) NOT NULL DEFAULT 1, `muted_conversation_ids` TEXT NULL, `updated_at` BIGINT NOT NULL, PRIMARY KEY (`uid`)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci"
      );
   }

   @Override
   public void upsertDevice(PushDevice d) {
      this.jdbc.update(
         "INSERT INTO push_device (device_key, uid, platform, provider, token, apns_environment, app_version, locale, created_at, updated_at) VALUES (?,?,?,?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE uid=VALUES(uid), platform=VALUES(platform), provider=VALUES(provider), token=VALUES(token), apns_environment=VALUES(apns_environment), app_version=VALUES(app_version), locale=VALUES(locale), updated_at=VALUES(updated_at)",
         d.getDeviceKey(), d.getUid(), d.getPlatform(), d.getProvider(), d.getToken(), d.getApnsEnvironment(), d.getAppVersion(), d.getLocale(), d.getCreatedAt(), d.getUpdatedAt()
      );
   }

   @Override
   public Optional<PushDevice> findDevice(String deviceKey) {
      return this.jdbc.query("SELECT * FROM push_device WHERE device_key = ?", DEVICE_MAPPER, deviceKey).stream().findFirst();
   }

   @Override
   public void deleteDevice(String deviceKey) {
      this.jdbc.update("DELETE FROM push_device WHERE device_key = ?", deviceKey);
   }

   @Override
   public List<PushDevice> listDevices(String uid) {
      return this.jdbc.query("SELECT * FROM push_device WHERE uid = ? LIMIT 20", DEVICE_MAPPER, uid);
   }

   @Override
   public Optional<PushSettings> findSettings(String uid) {
      return this.jdbc.query("SELECT * FROM push_settings WHERE uid = ?", (rs, i) -> {
         String muted = rs.getString("muted_conversation_ids");
         List<String> ids = new ArrayList<>();
         if (muted != null && !muted.isBlank()) {
            Arrays.stream(muted.split(",")).map(String::trim).filter(s -> !s.isEmpty()).forEach(ids::add);
         }
         return PushSettings.builder()
            .uid(uid)
            .enabled(rs.getBoolean("enabled"))
            .showPreview(rs.getBoolean("show_preview"))
            .sound(rs.getBoolean("sound"))
            .friendRequest(rs.getBoolean("friend_request"))
            .mutedConversationIds(ids)
            .updatedAt(rs.getLong("updated_at"))
            .build();
      }, uid).stream().findFirst();
   }

   @Override
   public PushSettings saveSettings(PushSettings s) {
      String muted = s.getMutedConversationIds() == null ? "" : String.join(",", s.getMutedConversationIds());
      this.jdbc.update(
         "INSERT INTO push_settings (uid, enabled, show_preview, sound, friend_request, muted_conversation_ids, updated_at) VALUES (?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE enabled=VALUES(enabled), show_preview=VALUES(show_preview), sound=VALUES(sound), friend_request=VALUES(friend_request), muted_conversation_ids=VALUES(muted_conversation_ids), updated_at=VALUES(updated_at)",
         s.getUid(), s.isEnabled(), s.isShowPreview(), s.isSound(), s.isFriendRequest(), muted, s.getUpdatedAt()
      );
      return s;
   }
}
