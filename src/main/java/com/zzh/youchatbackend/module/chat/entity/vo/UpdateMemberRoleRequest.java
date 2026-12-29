package com.zzh.youchatbackend.module.chat.entity.vo;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMemberRoleRequest {
   /** ADMIN | MEMBER */
   @NotBlank(message = "role is required")
   private String role;
}
