package com.zzh.youchatbackend.module.push.sender;

import java.util.Map;

/**
 * Provider-agnostic notification content.
 *
 * @param type           NEW_MESSAGE | FRIEND_REQUEST | TEST
 * @param title          notification title (sender nickname or app name)
 * @param body           notification body (message preview or generic text)
 * @param badge          total unread count for the app icon badge
 * @param sound          whether to play a sound
 * @param threadId       grouping key (conversationId for chats)
 * @param data           extra key/values routed to the client (conversationId, senderUid, msgId, seq ...)
 */
public record PushPayload(String type, String title, String body, int badge, boolean sound, String threadId, Map<String, String> data) {
}
