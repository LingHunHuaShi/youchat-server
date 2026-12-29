package com.zzh.youchatbackend.common.storage;

import com.zzh.youchatbackend.module.chat.entity.po.ChatMessage;

public record AppendMessageResult(ChatMessage message, boolean deduplicated) {
}
