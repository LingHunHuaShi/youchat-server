package com.zzh.youchatbackend.module.chat.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zzh.youchatbackend.common.entity.enums.GroupStatsEnum;
import com.zzh.youchatbackend.common.entity.enums.PrivacyLevelEnum;
import com.zzh.youchatbackend.common.entity.po.Group;
import com.zzh.youchatbackend.common.entity.query.GroupQuery;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.ContactRepository;
import com.zzh.youchatbackend.common.storage.GroupRepository;
import com.zzh.youchatbackend.module.chat.entity.enums.ContactStatusEnum;
import com.zzh.youchatbackend.module.chat.entity.enums.UserContactEnum;
import com.zzh.youchatbackend.module.chat.entity.po.Contact;
import com.zzh.youchatbackend.module.chat.entity.vo.GroupVO;
import com.zzh.youchatbackend.module.chat.service.GroupService;
import com.zzh.youchatbackend.module.utils.StringUtils;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class GroupServiceImpl implements GroupService {
   private final GroupRepository groupRepository;
   private final ContactRepository contactRepository;
   private final Environment environment;
   private final StringUtils stringUtils;

   public GroupServiceImpl(GroupRepository groupRepository, ContactRepository contactRepository, Environment environment, StringUtils stringUtils) {
      this.groupRepository = groupRepository;
      this.contactRepository = contactRepository;
      this.environment = environment;
      this.stringUtils = stringUtils;
   }

   private void updateGroupAvatar(String groupId, MultipartFile avatarFile, MultipartFile avatarCover) {
      String avatarFolderPath = this.environment.getProperty("project.folder", "/tmp/youchat")
         + this.environment.getProperty("file.avatar.path", "/file/avatar/");
      File avatarFolder = new File(avatarFolderPath);
      if (!avatarFolder.exists() && !avatarFolder.mkdirs()) {
         throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to create avatar folder");
      } else {
         String avatarFilePath = avatarFolderPath + groupId + this.environment.getProperty("file.avatar.fileExtension", ".png");
         String avatarCoverPath = avatarFolderPath + groupId + this.environment.getProperty("file.avatar.coverExtension", "_cover.png");

         try {
            avatarFile.transferTo(new File(avatarFilePath));
            avatarCover.transferTo(new File(avatarCoverPath));
         } catch (IOException var9) {
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to save avatar file", var9);
         }
      }
   }

   @Override
   public List<Group> getGroupList(GroupQuery groupQuery) {
      return this.groupRepository.findList(groupQuery);
   }

   @Override
   public Page<Group> getPagedGroupList(GroupQuery groupQuery, Integer pageNum, Integer pageSize) {
      int safePage = pageNum != null && pageNum >= 1 ? pageNum : 1;
      int safeSize = pageSize != null && pageSize >= 1 ? Math.min(pageSize, 100) : 10;
      List<Group> all = this.groupRepository.findList(groupQuery);
      int start = Math.min((safePage - 1) * safeSize, all.size());
      int end = Math.min(start + safeSize, all.size());
      Page<Group> page = new Page<>((long)safePage, (long)safeSize, (long)all.size());
      page.setRecords(all.subList(start, end));
      return page;
   }

   @Override
   public Group createGroup(GroupVO groupVO, String callerUid) {
      if (groupVO.getGroupName() != null && !groupVO.getGroupName().isBlank()) {
         int maxGroups = Integer.parseInt(this.environment.getProperty("group.maxGroupPerUser", "10"));
         if (this.groupRepository.findByOwnerUid(callerUid).size() >= maxGroups) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Group count reached limit");
         } else {
            LocalDateTime now = LocalDateTime.now();
            Group group = Group.builder()
               .groupName(groupVO.getGroupName().trim())
               .ownerUid(callerUid)
               .gid(this.stringUtils.getRandomGid())
               .privacyLevel(groupVO.getPrivacyLevel() == null ? PrivacyLevelEnum.LEVEL_1 : groupVO.getPrivacyLevel())
               .groupStats(GroupStatsEnum.NORMAL)
               .createTime(now)
               .updateTime(now)
               .groupNotice(groupVO.getGroupNotice() != null ? groupVO.getGroupNotice() : this.environment.getProperty("group.defaultNotice", ""))
               .build();
            this.groupRepository.save(group);
            Contact contact = Contact.builder()
               .uid(callerUid)
               .contactId(group.getGid())
               .contactType(UserContactEnum.GROUP)
               .status(ContactStatusEnum.NORMAL)
               .createTime(now)
               .updateTime(now)
               .build();
            this.contactRepository.upsert(contact);
            if (groupVO.getAvatarCover() != null && groupVO.getAvatarFile() != null) {
               this.updateGroupAvatar(group.getGid(), groupVO.getAvatarFile(), groupVO.getAvatarCover());
            }

            return group;
         }
      } else {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Group name cannot be empty");
      }
   }

   @Override
   public Group updateGroup(GroupVO groupVO, String callerUid) {
      if (groupVO.getGid() != null && !groupVO.getGid().isBlank()) {
         Group existing = this.groupRepository.findByGid(groupVO.getGid()).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Group not found"));
         if (!callerUid.equals(existing.getOwnerUid())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "You are not the owner of this group");
         } else {
            if (groupVO.getGroupName() != null && !groupVO.getGroupName().isBlank()) {
               existing.setGroupName(groupVO.getGroupName().trim());
            }

            if (groupVO.getGroupNotice() != null) {
               existing.setGroupNotice(groupVO.getGroupNotice());
            }

            if (groupVO.getPrivacyLevel() != null) {
               existing.setPrivacyLevel(groupVO.getPrivacyLevel());
            }

            existing.setUpdateTime(LocalDateTime.now());
            this.groupRepository.update(existing);
            if (groupVO.getAvatarCover() != null && groupVO.getAvatarFile() != null) {
               this.updateGroupAvatar(existing.getGid(), groupVO.getAvatarFile(), groupVO.getAvatarCover());
            }

            return existing;
         }
      } else {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Group id is required");
      }
   }

   @Override
   public void deleteGroup(String groupId, String callerUid) {
      Group existing = this.groupRepository.findByGid(groupId).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Group not found"));
      if (!callerUid.equals(existing.getOwnerUid())) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "You are not the owner of this group");
      } else {
         this.groupRepository.deleteByGid(groupId);
      }
   }

   @Override
   public byte[] getGroupCover(String groupId, String callerUid, boolean isAvatar) {
      if (this.contactRepository.find(callerUid, groupId).isEmpty()) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "You are not a member of this group");
      } else {
         String avatarFolderPath = this.environment.getProperty("project.folder", "/tmp/youchat")
            + this.environment.getProperty("file.avatar.path", "/file/avatar/");
         String imagePath = isAvatar ? avatarFolderPath + groupId + ".png" : avatarFolderPath + groupId + "_cover.png";
         File imageFile = new File(imagePath);
         if (!imageFile.exists()) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "Avatar file not found");
         } else {
            try {
               return Files.readAllBytes(imageFile.toPath());
            } catch (IOException var8) {
               throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Avatar file read error", var8);
            }
         }
      }
   }
}
