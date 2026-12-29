package com.zzh.youchatbackend.module.chat.entity.vo;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateGroupMemberMeRequest {
   @Size(max = 32, message = "nicknameInGroup is too long")
   private String nicknameInGroup;
}
