package com.zzh.youchatbackend.module.chat.entity.vo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InviteGroupMembersRequest {
   @NotEmpty(message = "memberUids cannot be empty")
   @Size(max = 100, message = "Cannot invite more than 100 users at once")
   private List<String> memberUids;
   @Size(max = 200, message = "reason is too long")
   private String reason;
}
