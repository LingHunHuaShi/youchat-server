package com.zzh.youchatbackend.common.storage.firestore;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Map;

final class FirestoreSupport {
   private FirestoreSupport() {
   }

   static Long toEpochMillis(LocalDateTime dateTime) {
      return dateTime == null ? null : dateTime.toInstant(ZoneOffset.UTC).toEpochMilli();
   }

   static LocalDateTime fromEpochMillis(Object value) {
      if (value == null) {
         return null;
      } else {
         long millis = ((Number)value).longValue();
         return LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneOffset.UTC);
      }
   }

   static String getString(Map<String, Object> data, String key) {
      Object val = data.get(key);
      return val == null ? null : val.toString();
   }

   static long getLong(Map<String, Object> data, String key, long defaultValue) {
      return data.get(key) instanceof Number num ? num.longValue() : defaultValue;
   }

   static int getInt(Map<String, Object> data, String key, int defaultValue) {
      return data.get(key) instanceof Number num ? num.intValue() : defaultValue;
   }

   static boolean getBoolean(Map<String, Object> data, String key, boolean defaultValue) {
      return data.get(key) instanceof Boolean b ? b : defaultValue;
   }

   static String safeDocId(String raw) {
      return raw.replace("/", "_");
   }

   static String seqDocId(long seq) {
      return String.format("%020d", seq);
   }
}
