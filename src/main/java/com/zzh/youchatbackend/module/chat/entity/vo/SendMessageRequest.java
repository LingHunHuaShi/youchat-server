package com.zzh.youchatbackend.module.chat.entity.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendMessageRequest {
   @NotBlank(message = "clientMsgId is required")
   @Size(max = 64, message = "clientMsgId is too long")
   private String clientMsgId;
   @Size(max = 4000, message = "Message content exceeds 4000 characters")
   private String content;
   private String msgType;
   private String mediaId;
   private String replyToMsgId;
   private List<String> mentionedUids;
   @Size(max = 128, message = "Forward title is too long")
   private String forwardTitle;
   @Size(max = 60000, message = "Forward payload is too large")
   private String forwardItemsJson;

   public SendMessageRequest(String clientMsgId, String content, String msgType) {
      this.clientMsgId = clientMsgId;
      this.content = content;
      this.msgType = msgType;
   }
}
