package com.zzh.youchatbackend.module.chat.entity.vo;

import jakarta.validation.constraints.NotEmpty;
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
public class ForwardMessagesRequest {
   /** SINGLE | MERGED */
   @NotBlank(message = "mode is required")
   private String mode;
   @NotBlank(message = "sourceConversationId is required")
   private String sourceConversationId;
   @NotEmpty(message = "messageIds cannot be empty")
   @Size(max = 50, message = "Cannot forward more than 50 messages at once")
   private List<String> messageIds;
   @NotEmpty(message = "targetConversationIds cannot be empty")
   @Size(max = 10, message = "Cannot forward to more than 10 conversations at once")
   private List<String> targetConversationIds;
   @Size(max = 128, message = "title is too long")
   private String title;
}
