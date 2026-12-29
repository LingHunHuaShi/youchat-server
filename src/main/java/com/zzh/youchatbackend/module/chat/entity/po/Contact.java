package com.zzh.youchatbackend.module.chat.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zzh.youchatbackend.module.chat.entity.enums.ContactStatusEnum;
import com.zzh.youchatbackend.module.chat.entity.enums.UserContactEnum;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("contact")
public class Contact {
   @TableId(value = "uid", type = IdType.INPUT)
   private String uid;
   @TableField("contact_id")
   private String contactId;
   @TableField("contact_type")
   private UserContactEnum contactType;
   @TableField("create_time")
   private LocalDateTime createTime;
   @TableField("status")
   private ContactStatusEnum status;
   @TableField("update_time")
   private LocalDateTime updateTime;
   @TableField("remark")
   private String remark;
   @TableField("group_name")
   private String groupName;
}
