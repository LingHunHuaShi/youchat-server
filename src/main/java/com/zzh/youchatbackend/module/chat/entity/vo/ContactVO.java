package com.zzh.youchatbackend.module.chat.entity.vo;

import com.zzh.youchatbackend.module.common.entity.vo.UserVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactVO {
   private String uid;
   private String contactId;
   private String status;
   private String conversationId;
   private UserVO user;
   private String remark;
   private String groupName;
}
