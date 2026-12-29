package com.zzh.youchatbackend.module.chat.entity.vo;

import com.zzh.youchatbackend.module.common.entity.vo.UserVO;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageReadReceiptVO {
   private String conversationId;
   private long seq;
   private int readCount;
   private int totalRecipients;
   private List<UserVO> readMembers;
   private List<UserVO> unreadMembers;
}
