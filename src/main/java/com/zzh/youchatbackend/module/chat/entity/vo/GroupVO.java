package com.zzh.youchatbackend.module.chat.entity.vo;

import com.zzh.youchatbackend.common.entity.po.Group;
import org.springframework.web.multipart.MultipartFile;

public class GroupVO extends Group {
   private MultipartFile avatarFile;
   private MultipartFile avatarCover;

   public GroupVO() {
   }

   public GroupVO(Group group, MultipartFile avatarFile, MultipartFile avatarCover) {
      this.setGid(group.getGid());
      this.setGroupName(group.getGroupName());
      this.setGroupNotice(group.getGroupNotice());
      this.setOwnerUid(group.getOwnerUid());
      this.setPrivacyLevel(group.getPrivacyLevel());
      this.setGroupStats(group.getGroupStats());
      this.setCreateTime(group.getCreateTime());
      this.setUpdateTime(group.getUpdateTime());
      this.setAvatarCover(avatarCover);
      this.setAvatarFile(avatarFile);
   }

   public MultipartFile getAvatarFile() {
      return this.avatarFile;
   }

   public MultipartFile getAvatarCover() {
      return this.avatarCover;
   }

   public void setAvatarFile(final MultipartFile avatarFile) {
      this.avatarFile = avatarFile;
   }

   public void setAvatarCover(final MultipartFile avatarCover) {
      this.avatarCover = avatarCover;
   }
}
