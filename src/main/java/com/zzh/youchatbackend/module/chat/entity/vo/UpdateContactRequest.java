package com.zzh.youchatbackend.module.chat.entity.vo;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateContactRequest {
   @Size(max = 64, message = "remark is too long")
   private String remark;
   @Size(max = 32, message = "groupName is too long")
   private String groupName;
}
