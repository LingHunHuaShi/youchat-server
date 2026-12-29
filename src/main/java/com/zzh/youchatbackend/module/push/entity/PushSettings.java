package com.zzh.youchatbackend.module.push.entity;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Per-user (account level, synced across devices) notification preferences.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PushSettings {
   private String uid;
   /** Master switch: receive offline push notifications at all. */
   @Builder.Default
   private boolean enabled = true;
   /** Show sender name + message content; otherwise a generic "new message" text is sent. */
   @Builder.Default
   private boolean showPreview = true;
   /** Play the notification sound (APNs "sound"; Android uses the local channel config). */
   @Builder.Default
   private boolean sound = true;
   /** Notify on incoming friend requests. */
   @Builder.Default
   private boolean friendRequest = true;
   /** Conversations muted by the user (no push for these). */
   @Builder.Default
   private List<String> mutedConversationIds = new ArrayList<>();
   private long updatedAt;

   public static PushSettings defaults(String uid) {
      return PushSettings.builder().uid(uid).build();
   }
}
