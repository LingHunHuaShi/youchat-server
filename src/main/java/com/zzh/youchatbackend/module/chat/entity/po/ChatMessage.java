package com.zzh.youchatbackend.module.chat.entity.po;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {
   private String msgId;
   private String conversationId;
   private long seq;
   private String clientMsgId;
   private String senderUid;
   private String receiverUid;
   /** TEXT | IMAGE | VOICE | FILE | VIDEO | FORWARD | SYSTEM */
   private String msgType;
   private String content;
   private long createdAt;

   // Rich media metadata
   private String mediaId;
   private String mediaUrl;
   private String thumbnailUrl;
   private String fileName;
   private String mimeType;
   private Long fileSize;
   private Integer mediaWidth;
   private Integer mediaHeight;
   private Long mediaDurationMs;

   // Reply / quote metadata
   private String replyToMsgId;
   private Long replyToSeq;
   private String replyToSenderUid;
   private String replyToSenderName;
   private String replyToPreview;

   // Mentions ("ALL" or member UIDs)
   private List<String> mentionedUids;

   // Recall metadata
   private boolean recalled;
   private Long recalledAt;
   private String recalledByUid;

   // Merged forward metadata
   private String forwardTitle;
   private String forwardItemsJson;
}
