package com.zzh.youchatbackend.module.chat.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zzh.youchatbackend.common.entity.enums.GroupStatsEnum;
import com.zzh.youchatbackend.common.entity.enums.PrivacyLevelEnum;
import com.zzh.youchatbackend.common.entity.po.Group;
import com.zzh.youchatbackend.common.entity.po.User;
import com.zzh.youchatbackend.common.entity.query.GroupQuery;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.ContactRepository;
import com.zzh.youchatbackend.common.storage.ConversationRepository;
import com.zzh.youchatbackend.common.storage.GroupJoinRequestRepository;
import com.zzh.youchatbackend.common.storage.GroupMemberRepository;
import com.zzh.youchatbackend.common.storage.GroupRepository;
import com.zzh.youchatbackend.common.storage.MessageRepository;
import com.zzh.youchatbackend.common.storage.UserRepository;
import com.zzh.youchatbackend.module.chat.entity.enums.ContactStatusEnum;
import com.zzh.youchatbackend.module.chat.entity.enums.GroupMemberRole;
import com.zzh.youchatbackend.module.chat.entity.enums.UserContactEnum;
import com.zzh.youchatbackend.module.chat.entity.po.ChatMessage;
import com.zzh.youchatbackend.module.chat.entity.po.Contact;
import com.zzh.youchatbackend.module.chat.entity.po.Conversation;
import com.zzh.youchatbackend.module.chat.entity.po.GroupJoinRequest;
import com.zzh.youchatbackend.module.chat.entity.po.GroupMember;
import com.zzh.youchatbackend.module.chat.entity.vo.CreateGroupRequest;
import com.zzh.youchatbackend.module.chat.entity.vo.GroupDetailVO;
import com.zzh.youchatbackend.module.chat.entity.vo.GroupJoinRequestVO;
import com.zzh.youchatbackend.module.chat.entity.vo.GroupMemberVO;
import com.zzh.youchatbackend.module.chat.entity.vo.GroupVO;
import com.zzh.youchatbackend.module.chat.entity.vo.UpdateGroupRequest;
import com.zzh.youchatbackend.module.chat.service.GroupService;
import com.zzh.youchatbackend.module.common.entity.vo.UserVO;
import com.zzh.youchatbackend.module.media.entity.MediaObject;
import com.zzh.youchatbackend.module.media.service.MediaService;
import com.zzh.youchatbackend.module.utils.StringUtils;
import com.zzh.youchatbackend.module.ws.WebSocketSessionRegistry;
import com.zzh.youchatbackend.module.ws.WsFrame;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class GroupServiceImpl implements GroupService {
   private final GroupRepository groupRepository;
   private final GroupMemberRepository groupMemberRepository;
   private final GroupJoinRequestRepository joinRequestRepository;
   private final ContactRepository contactRepository;
   private final ConversationRepository conversationRepository;
   private final MessageRepository messageRepository;
   private final UserRepository userRepository;
   private final MediaService mediaService;
   private final WebSocketSessionRegistry sessionRegistry;
   private final Environment environment;
   private final StringUtils stringUtils;

   public GroupServiceImpl(
      GroupRepository groupRepository,
      GroupMemberRepository groupMemberRepository,
      GroupJoinRequestRepository joinRequestRepository,
      ContactRepository contactRepository,
      ConversationRepository conversationRepository,
      MessageRepository messageRepository,
      UserRepository userRepository,
      MediaService mediaService,
      WebSocketSessionRegistry sessionRegistry,
      Environment environment,
      StringUtils stringUtils
   ) {
      this.groupRepository = groupRepository;
      this.groupMemberRepository = groupMemberRepository;
      this.joinRequestRepository = joinRequestRepository;
      this.contactRepository = contactRepository;
      this.conversationRepository = conversationRepository;
      this.messageRepository = messageRepository;
      this.userRepository = userRepository;
      this.mediaService = mediaService;
      this.sessionRegistry = sessionRegistry;
      this.environment = environment;
      this.stringUtils = stringUtils;
   }

   private void updateGroupAvatar(String groupId, MultipartFile avatarFile, MultipartFile avatarCover) {
      String avatarFolderPath = this.environment.getProperty("project.folder", "/tmp/youchat")
         + this.environment.getProperty("file.avatar.path", "/file/avatar/");
      File avatarFolder = new File(avatarFolderPath);
      if (!avatarFolder.exists() && !avatarFolder.mkdirs()) {
         throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to create avatar folder");
      }
      String avatarFilePath = avatarFolderPath + groupId + this.environment.getProperty("file.avatar.fileExtension", ".png");
      String avatarCoverPath = avatarFolderPath + groupId + this.environment.getProperty("file.avatar.coverExtension", "_cover.png");
      try {
         avatarFile.transferTo(new File(avatarFilePath));
         avatarCover.transferTo(new File(avatarCoverPath));
      } catch (IOException e) {
         throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to save avatar file", e);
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
      if (groupVO.getGroupName() == null || groupVO.getGroupName().isBlank()) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Group name cannot be empty");
      }
      CreateGroupRequest req = CreateGroupRequest.builder()
         .groupName(groupVO.getGroupName())
         .groupNotice(groupVO.getGroupNotice())
         .privacyLevel(groupVO.getPrivacyLevel())
         .joinApprovalRequired(groupVO.getJoinApprovalRequired())
         .build();
      GroupDetailVO detail = this.createGroupJson(req, callerUid, null);
      if (groupVO.getAvatarCover() != null && groupVO.getAvatarFile() != null) {
         this.updateGroupAvatar(detail.getGid(), groupVO.getAvatarFile(), groupVO.getAvatarCover());
      }
      return this.groupRepository.findByGid(detail.getGid()).orElseThrow();
   }

   @Override
   public Group updateGroup(GroupVO groupVO, String callerUid) {
      if (groupVO.getGid() == null || groupVO.getGid().isBlank()) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Group id is required");
      }
      UpdateGroupRequest req = UpdateGroupRequest.builder()
         .groupName(groupVO.getGroupName())
         .groupNotice(groupVO.getGroupNotice())
         .privacyLevel(groupVO.getPrivacyLevel())
         .joinApprovalRequired(groupVO.getJoinApprovalRequired())
         .build();
      this.updateGroupJson(groupVO.getGid(), req, callerUid, null);
      if (groupVO.getAvatarCover() != null && groupVO.getAvatarFile() != null) {
         this.updateGroupAvatar(groupVO.getGid(), groupVO.getAvatarFile(), groupVO.getAvatarCover());
      }
      return this.groupRepository.findByGid(groupVO.getGid()).orElseThrow();
   }

   @Override
   public void deleteGroup(String groupId, String callerUid) {
      Group existing = this.requireActiveGroup(groupId);
      if (!callerUid.equals(existing.getOwnerUid())) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "Only group owner can dissolve this group");
      }
      long nowMs = System.currentTimeMillis();
      List<GroupMember> members = this.groupMemberRepository.listByGid(groupId);
      existing.setGroupStats(GroupStatsEnum.DISBANDED);
      existing.setUpdateTime(LocalDateTime.now());
      this.groupRepository.update(existing);

      String cid = Conversation.groupConversationId(groupId);
      this.conversationRepository.markConversationDissolved(cid, nowMs);
      this.emitSystemMessage(cid, callerUid, "群主已解散该群", members.stream().map(GroupMember::getUid).toList(), nowMs);

      WsFrame frame = WsFrame.builder().type("GROUP_DISMISSED").payload(Map.of("gid", groupId, "conversationId", cid)).build();
      for (GroupMember m : members) {
         this.contactRepository.delete(m.getUid(), groupId);
         this.sessionRegistry.sendToUser(m.getUid(), frame);
      }
      this.groupMemberRepository.deleteAllByGid(groupId);
   }

   @Override
   public byte[] getGroupCover(String groupId, String callerUid, boolean isAvatar) {
      if (this.groupMemberRepository.find(groupId, callerUid).isEmpty() && this.contactRepository.find(callerUid, groupId).isEmpty()) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "You are not a member of this group");
      }
      String avatarFolderPath = this.environment.getProperty("project.folder", "/tmp/youchat")
         + this.environment.getProperty("file.avatar.path", "/file/avatar/");
      String imagePath = isAvatar ? avatarFolderPath + groupId + ".png" : avatarFolderPath + groupId + "_cover.png";
      File imageFile = new File(imagePath);
      if (!imageFile.exists()) {
         throw new BusinessException(HttpStatus.NOT_FOUND, "Avatar file not found");
      }
      try {
         return Files.readAllBytes(imageFile.toPath());
      } catch (IOException e) {
         throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Avatar file read error", e);
      }
   }

   @Override
   public GroupDetailVO createGroupJson(CreateGroupRequest req, String callerUid, String apiBaseUrl) {
      if (req.getGroupName() == null || req.getGroupName().isBlank()) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Group name cannot be empty");
      }
      int maxGroups = Integer.parseInt(this.environment.getProperty("group.maxGroupPerUser", "20"));
      long ownedActive = this.groupRepository.findByOwnerUid(callerUid).stream()
         .filter(g -> g.getGroupStats() != GroupStatsEnum.DISBANDED).count();
      if (ownedActive >= maxGroups) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Group count reached limit");
      }

      LocalDateTime now = LocalDateTime.now();
      long nowMs = System.currentTimeMillis();
      PrivacyLevelEnum privacy = req.getPrivacyLevel() == null ? PrivacyLevelEnum.LEVEL_1 : req.getPrivacyLevel();
      boolean approval = req.getJoinApprovalRequired() != null ? req.getJoinApprovalRequired() : (privacy == PrivacyLevelEnum.LEVEL_1);
      String avatarUrl = null;
      String avatarMediaId = null;
      if (req.getAvatarMediaId() != null && !req.getAvatarMediaId().isBlank()) {
         MediaObject media = this.mediaService.requireReady(req.getAvatarMediaId().trim());
         if (!callerUid.equals(media.getOwnerUid())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "Not owner of avatar media");
         }
         avatarMediaId = media.getMediaId();
         avatarUrl = this.mediaService.buildDownloadUrl(media, apiBaseUrl, media.getThumbnailKey() != null);
      }

      String gid = this.stringUtils.getRandomGid();
      Group group = Group.builder()
         .gid(gid)
         .groupName(req.getGroupName().trim())
         .groupNotice(req.getGroupNotice() != null ? req.getGroupNotice().trim() : this.environment.getProperty("group.defaultNotice", ""))
         .ownerUid(callerUid)
         .privacyLevel(privacy)
         .groupStats(GroupStatsEnum.NORMAL)
         .avatarUrl(avatarUrl)
         .avatarMediaId(avatarMediaId)
         .maxMembers(500)
         .joinApprovalRequired(approval)
         .createTime(now)
         .updateTime(now)
         .build();
      this.groupRepository.save(group);

      Set<String> memberUids = new LinkedHashSet<>();
      memberUids.add(callerUid);
      if (req.getMemberUids() != null) {
         for (String uid : req.getMemberUids()) {
            if (uid != null && !uid.isBlank() && !uid.equals(callerUid) && this.userRepository.findByUid(uid.trim()).isPresent()) {
               memberUids.add(uid.trim());
            }
         }
      }

      for (String uid : memberUids) {
         GroupMemberRole role = uid.equals(callerUid) ? GroupMemberRole.OWNER : GroupMemberRole.MEMBER;
         this.groupMemberRepository.upsert(GroupMember.builder()
            .gid(gid).uid(uid).role(role).invitedByUid(uid.equals(callerUid) ? null : callerUid)
            .joinedAt(nowMs).updatedAt(nowMs).build());
         this.contactRepository.upsert(Contact.builder()
            .uid(uid).contactId(gid).contactType(UserContactEnum.GROUP)
            .status(ContactStatusEnum.NORMAL).createTime(now).updateTime(now).build());
      }

      String cid = Conversation.groupConversationId(gid);
      List<String> participantList = new ArrayList<>(memberUids);
      this.conversationRepository.createGroupConversation(gid, participantList, nowMs);
      String creatorName = this.displayName(callerUid);
      this.emitSystemMessage(cid, callerUid, creatorName + " 创建了群聊", participantList, nowMs);

      GroupDetailVO detail = this.toDetailVO(group, participantList.size(), GroupMemberRole.OWNER);
      this.broadcastGroupUpdated(gid, cid, participantList, "CREATED");
      return detail;
   }

   @Override
   public List<GroupDetailVO> listMyGroups(String callerUid) {
      List<GroupMember> memberships = this.groupMemberRepository.listByUid(callerUid);
      List<GroupDetailVO> result = new ArrayList<>();
      for (GroupMember m : memberships) {
         Optional<Group> gOpt = this.groupRepository.findByGid(m.getGid());
         if (gOpt.isPresent() && gOpt.get().getGroupStats() != GroupStatsEnum.DISBANDED) {
            Group g = gOpt.get();
            int count = this.groupMemberRepository.listByGid(g.getGid()).size();
            result.add(this.toDetailVO(g, count, m.getRole()));
         }
      }
      return result;
   }

   @Override
   public List<GroupDetailVO> searchGroups(String keyword, int limit, String callerUid) {
      if (keyword == null || keyword.isBlank()) {
         return List.of();
      }
      String lower = keyword.trim().toLowerCase(Locale.ROOT);
      int safeLimit = Math.max(1, Math.min(limit, 50));
      List<GroupDetailVO> result = new ArrayList<>();
      for (Group g : this.groupRepository.findList(null)) {
         if (g.getGroupStats() == GroupStatsEnum.DISBANDED) {
            continue;
         }
         boolean match = (g.getGid() != null && g.getGid().toLowerCase(Locale.ROOT).contains(lower))
            || (g.getGroupName() != null && g.getGroupName().toLowerCase(Locale.ROOT).contains(lower));
         if (match) {
            int count = this.groupMemberRepository.listByGid(g.getGid()).size();
            GroupMemberRole myRole = this.groupMemberRepository.find(g.getGid(), callerUid).map(GroupMember::getRole).orElse(null);
            result.add(this.toDetailVO(g, count, myRole));
            if (result.size() >= safeLimit) {
               break;
            }
         }
      }
      return result;
   }

   @Override
   public GroupDetailVO getGroupDetail(String gid, String callerUid) {
      Group group = this.groupRepository.findByGid(gid)
         .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Group not found"));
      int count = this.groupMemberRepository.listByGid(gid).size();
      GroupMemberRole myRole = this.groupMemberRepository.find(gid, callerUid).map(GroupMember::getRole).orElse(null);
      return this.toDetailVO(group, count, myRole);
   }

   @Override
   public GroupDetailVO updateGroupJson(String gid, UpdateGroupRequest req, String callerUid, String apiBaseUrl) {
      Group existing = this.requireActiveGroup(gid);
      GroupMember caller = this.requireRoleAtLeast(gid, callerUid, GroupMemberRole.ADMIN);
      List<String> changed = new ArrayList<>();

      if (req.getGroupName() != null && !req.getGroupName().isBlank()) {
         existing.setGroupName(req.getGroupName().trim());
         changed.add("群名称");
      }
      if (req.getGroupNotice() != null) {
         existing.setGroupNotice(req.getGroupNotice().trim());
         changed.add("群公告");
      }
      if (req.getPrivacyLevel() != null) {
         existing.setPrivacyLevel(req.getPrivacyLevel());
      }
      if (req.getJoinApprovalRequired() != null) {
         existing.setJoinApprovalRequired(req.getJoinApprovalRequired());
      }
      if (req.getAvatarMediaId() != null && !req.getAvatarMediaId().isBlank()) {
         MediaObject media = this.mediaService.requireReady(req.getAvatarMediaId().trim());
         if (!callerUid.equals(media.getOwnerUid())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "Not owner of avatar media");
         }
         existing.setAvatarMediaId(media.getMediaId());
         existing.setAvatarUrl(this.mediaService.buildDownloadUrl(media, apiBaseUrl, media.getThumbnailKey() != null));
         changed.add("群头像");
      } else if (req.getAvatarUrl() != null && !req.getAvatarUrl().isBlank()) {
         existing.setAvatarUrl(req.getAvatarUrl().trim());
         changed.add("群头像");
      }
      existing.setUpdateTime(LocalDateTime.now());
      this.groupRepository.update(existing);

      List<GroupMember> members = this.groupMemberRepository.listByGid(gid);
      List<String> memberUids = members.stream().map(GroupMember::getUid).toList();
      String cid = Conversation.groupConversationId(gid);
      if (!changed.isEmpty()) {
         this.emitSystemMessage(cid, callerUid, this.displayName(callerUid) + " 更新了" + String.join("、", changed), memberUids, System.currentTimeMillis());
      }
      this.broadcastGroupUpdated(gid, cid, memberUids, "UPDATED");
      return this.toDetailVO(existing, members.size(), caller.getRole());
   }

   @Override
   public GroupDetailVO updateGroupAvatar(String gid, String mediaId, String avatarUrl, String callerUid, String apiBaseUrl) {
      return this.updateGroupJson(gid, UpdateGroupRequest.builder().avatarMediaId(mediaId).avatarUrl(avatarUrl).build(), callerUid, apiBaseUrl);
   }

   @Override
   public List<GroupMemberVO> listMembers(String gid, String callerUid) {
      this.requireActiveGroup(gid);
      this.requireMember(gid, callerUid);
      return this.groupMemberRepository.listByGid(gid).stream().map(this::toMemberVO).toList();
   }

   @Override
   public Map<String, Object> inviteMembers(String gid, List<String> memberUids, String reason, String callerUid) {
      Group group = this.requireActiveGroup(gid);
      GroupMember caller = this.requireMember(gid, callerUid);
      int maxMembers = group.getMaxMembers() == null ? 500 : group.getMaxMembers();
      List<GroupMember> current = this.groupMemberRepository.listByGid(gid);
      boolean directAdd = caller.getRole() == GroupMemberRole.OWNER
         || caller.getRole() == GroupMemberRole.ADMIN
         || !Boolean.TRUE.equals(group.getJoinApprovalRequired());

      List<String> added = new ArrayList<>();
      List<String> requested = new ArrayList<>();
      long nowMs = System.currentTimeMillis();
      String cid = Conversation.groupConversationId(gid);

      for (String rawUid : memberUids) {
         if (rawUid == null || rawUid.isBlank()) {
            continue;
         }
         String targetUid = rawUid.trim();
         if (this.userRepository.findByUid(targetUid).isEmpty()) {
            continue;
         }
         if (this.groupMemberRepository.find(gid, targetUid).isPresent()) {
            continue;
         }
         if (directAdd) {
            if (current.size() + added.size() >= maxMembers) {
               throw new BusinessException(HttpStatus.BAD_REQUEST, "Group member limit reached");
            }
            this.addMemberInternal(gid, targetUid, callerUid, nowMs);
            added.add(targetUid);
         } else {
            if (this.joinRequestRepository.findPending(gid, targetUid).isEmpty()) {
               GroupJoinRequest req = this.joinRequestRepository.save(GroupJoinRequest.builder()
                  .gid(gid).applicantUid(targetUid).inviterUid(callerUid)
                  .requestType("INVITE").reason(reason == null ? "" : reason.trim())
                  .status("PENDING").createdAt(nowMs).build());
               this.notifyAdminsJoinRequest(gid, req);
            }
            requested.add(targetUid);
         }
      }

      if (!added.isEmpty()) {
         List<String> allUids = this.groupMemberRepository.listByGid(gid).stream().map(GroupMember::getUid).toList();
         String names = String.join("、", added.stream().map(this::displayName).toList());
         this.emitSystemMessage(cid, callerUid, this.displayName(callerUid) + " 邀请 " + names + " 加入了群聊", allUids, nowMs);
         this.broadcastGroupUpdated(gid, cid, allUids, "MEMBERS_ADDED");
      }
      return Map.of("added", added, "pendingApproval", requested);
   }

   @Override
   public Map<String, Object> joinGroup(String gid, String reason, String callerUid) {
      Group group = this.requireActiveGroup(gid);
      if (this.groupMemberRepository.find(gid, callerUid).isPresent()) {
         return Map.of("status", "ALREADY_MEMBER", "conversationId", Conversation.groupConversationId(gid));
      }
      PrivacyLevelEnum privacy = group.getPrivacyLevel() == null ? PrivacyLevelEnum.LEVEL_1 : group.getPrivacyLevel();
      if (privacy == PrivacyLevelEnum.LEVEL_2) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "This group is invite-only");
      }
      long nowMs = System.currentTimeMillis();
      boolean requireApproval = Boolean.TRUE.equals(group.getJoinApprovalRequired()) || privacy == PrivacyLevelEnum.LEVEL_1;
      if (!requireApproval) {
         int maxMembers = group.getMaxMembers() == null ? 500 : group.getMaxMembers();
         if (this.groupMemberRepository.listByGid(gid).size() >= maxMembers) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Group member limit reached");
         }
         this.addMemberInternal(gid, callerUid, null, nowMs);
         String cid = Conversation.groupConversationId(gid);
         List<String> allUids = this.groupMemberRepository.listByGid(gid).stream().map(GroupMember::getUid).toList();
         this.emitSystemMessage(cid, callerUid, this.displayName(callerUid) + " 加入了群聊", allUids, nowMs);
         this.broadcastGroupUpdated(gid, cid, allUids, "MEMBER_JOINED");
         return Map.of("status", "JOINED", "conversationId", cid);
      }

      GroupJoinRequest req = this.joinRequestRepository.findPending(gid, callerUid).orElseGet(() -> {
         GroupJoinRequest created = this.joinRequestRepository.save(GroupJoinRequest.builder()
            .gid(gid).applicantUid(callerUid).requestType("APPLY")
            .reason(reason == null ? "" : reason.trim()).status("PENDING").createdAt(nowMs).build());
         this.notifyAdminsJoinRequest(gid, created);
         return created;
      });
      return Map.of("status", "PENDING", "requestId", req.getRequestId());
   }

   @Override
   public List<GroupJoinRequestVO> listGroupRequests(String gid, String callerUid) {
      this.requireActiveGroup(gid);
      this.requireRoleAtLeast(gid, callerUid, GroupMemberRole.ADMIN);
      return this.joinRequestRepository.listByGid(gid).stream().map(this::toJoinRequestVO).toList();
   }

   @Override
   public List<GroupJoinRequestVO> listPendingRequestsForAdmin(String callerUid) {
      List<String> adminGids = this.groupMemberRepository.listByUid(callerUid).stream()
         .filter(m -> m.getRole() == GroupMemberRole.OWNER || m.getRole() == GroupMemberRole.ADMIN)
         .map(GroupMember::getGid)
         .filter(gid -> this.groupRepository.findByGid(gid).map(g -> g.getGroupStats() != GroupStatsEnum.DISBANDED).orElse(false))
         .toList();
      return this.joinRequestRepository.listPendingByGids(adminGids).stream().map(this::toJoinRequestVO).toList();
   }

   @Override
   public GroupJoinRequestVO handleJoinRequest(String gid, String requestId, String action, String callerUid) {
      Group group = this.requireActiveGroup(gid);
      this.requireRoleAtLeast(gid, callerUid, GroupMemberRole.ADMIN);
      GroupJoinRequest req = this.joinRequestRepository.findById(requestId)
         .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Join request not found"));
      if (!gid.equals(req.getGid())) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Request does not belong to this group");
      }
      if (!"PENDING".equals(req.getStatus())) {
         throw new BusinessException(HttpStatus.CONFLICT, "Request already processed");
      }
      String act = action == null ? "" : action.trim().toUpperCase(Locale.ROOT);
      long nowMs = System.currentTimeMillis();
      if ("APPROVE".equals(act)) {
         if (this.groupMemberRepository.find(gid, req.getApplicantUid()).isEmpty()) {
            int maxMembers = group.getMaxMembers() == null ? 500 : group.getMaxMembers();
            if (this.groupMemberRepository.listByGid(gid).size() >= maxMembers) {
               throw new BusinessException(HttpStatus.BAD_REQUEST, "Group member limit reached");
            }
            this.addMemberInternal(gid, req.getApplicantUid(), req.getInviterUid(), nowMs);
            String cid = Conversation.groupConversationId(gid);
            List<String> allUids = this.groupMemberRepository.listByGid(gid).stream().map(GroupMember::getUid).toList();
            this.emitSystemMessage(cid, callerUid, this.displayName(req.getApplicantUid()) + " 已通过审批加入群聊", allUids, nowMs);
            this.broadcastGroupUpdated(gid, cid, allUids, "MEMBER_JOINED");
         }
         req.setStatus("APPROVED");
      } else if ("REJECT".equals(act)) {
         req.setStatus("REJECTED");
      } else {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Invalid action: " + action);
      }
      req.setOperatorUid(callerUid);
      req.setHandledAt(nowMs);
      this.joinRequestRepository.update(req);
      return this.toJoinRequestVO(req);
   }

   @Override
   public void kickMember(String gid, String targetUid, String callerUid) {
      this.requireActiveGroup(gid);
      if (callerUid.equals(targetUid)) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Use leave endpoint to exit the group");
      }
      GroupMember caller = this.requireRoleAtLeast(gid, callerUid, GroupMemberRole.ADMIN);
      GroupMember target = this.groupMemberRepository.find(gid, targetUid)
         .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Target user is not a member"));
      if (target.getRole() == GroupMemberRole.OWNER) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "Cannot remove group owner");
      }
      if (caller.getRole() == GroupMemberRole.ADMIN && target.getRole() == GroupMemberRole.ADMIN) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "Admin cannot remove another admin");
      }
      String cid = Conversation.groupConversationId(gid);
      this.groupMemberRepository.delete(gid, targetUid);
      this.contactRepository.delete(targetUid, gid);
      this.conversationRepository.removeGroupParticipant(gid, targetUid);

      List<String> remaining = this.groupMemberRepository.listByGid(gid).stream().map(GroupMember::getUid).toList();
      this.emitSystemMessage(cid, callerUid, this.displayName(targetUid) + " 已被移出群聊", remaining, System.currentTimeMillis());
      this.sessionRegistry.sendToUser(targetUid, WsFrame.builder().type("GROUP_MEMBER_REMOVED").payload(Map.of("gid", gid, "conversationId", cid, "uid", targetUid)).build());
      this.broadcastGroupUpdated(gid, cid, remaining, "MEMBER_REMOVED");
   }

   @Override
   public void leaveGroup(String gid, String callerUid) {
      this.requireActiveGroup(gid);
      GroupMember caller = this.requireMember(gid, callerUid);
      List<GroupMember> members = this.groupMemberRepository.listByGid(gid);
      if (caller.getRole() == GroupMemberRole.OWNER) {
         if (members.size() <= 1) {
            this.deleteGroup(gid, callerUid);
            return;
         }
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Owner must transfer ownership before leaving the group");
      }
      String cid = Conversation.groupConversationId(gid);
      this.groupMemberRepository.delete(gid, callerUid);
      this.contactRepository.delete(callerUid, gid);
      this.conversationRepository.removeGroupParticipant(gid, callerUid);

      List<String> remaining = this.groupMemberRepository.listByGid(gid).stream().map(GroupMember::getUid).toList();
      this.emitSystemMessage(cid, callerUid, this.displayName(callerUid) + " 退出了群聊", remaining, System.currentTimeMillis());
      this.sessionRegistry.sendToUser(callerUid, WsFrame.builder().type("GROUP_MEMBER_REMOVED").payload(Map.of("gid", gid, "conversationId", cid, "uid", callerUid)).build());
      this.broadcastGroupUpdated(gid, cid, remaining, "MEMBER_LEFT");
   }

   @Override
   public void transferOwner(String gid, String newOwnerUid, String callerUid) {
      Group group = this.requireActiveGroup(gid);
      if (!callerUid.equals(group.getOwnerUid())) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "Only group owner can transfer ownership");
      }
      if (callerUid.equals(newOwnerUid)) {
         return;
      }
      GroupMember newOwner = this.groupMemberRepository.find(gid, newOwnerUid)
         .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Target user is not a member of this group"));
      GroupMember oldOwner = this.requireMember(gid, callerUid);
      long nowMs = System.currentTimeMillis();
      oldOwner.setRole(GroupMemberRole.MEMBER);
      oldOwner.setUpdatedAt(nowMs);
      newOwner.setRole(GroupMemberRole.OWNER);
      newOwner.setUpdatedAt(nowMs);
      this.groupMemberRepository.upsert(oldOwner);
      this.groupMemberRepository.upsert(newOwner);

      group.setOwnerUid(newOwnerUid);
      group.setUpdateTime(LocalDateTime.now());
      this.groupRepository.update(group);

      List<String> allUids = this.groupMemberRepository.listByGid(gid).stream().map(GroupMember::getUid).toList();
      String cid = Conversation.groupConversationId(gid);
      this.emitSystemMessage(cid, callerUid, "群主已转让给 " + this.displayName(newOwnerUid), allUids, nowMs);
      this.broadcastGroupUpdated(gid, cid, allUids, "OWNER_TRANSFERRED");
   }

   @Override
   public GroupMemberVO updateMemberRole(String gid, String targetUid, String roleRaw, String callerUid) {
      Group group = this.requireActiveGroup(gid);
      if (!callerUid.equals(group.getOwnerUid())) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "Only group owner can change member roles");
      }
      if (callerUid.equals(targetUid)) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Cannot change owner's role directly");
      }
      String norm = roleRaw == null ? "" : roleRaw.trim().toUpperCase(Locale.ROOT);
      GroupMemberRole newRole = switch (norm) {
         case "ADMIN" -> GroupMemberRole.ADMIN;
         case "MEMBER" -> GroupMemberRole.MEMBER;
         default -> throw new BusinessException(HttpStatus.BAD_REQUEST, "Role must be ADMIN or MEMBER");
      };
      GroupMember target = this.groupMemberRepository.find(gid, targetUid)
         .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Target user is not a member"));
      target.setRole(newRole);
      target.setUpdatedAt(System.currentTimeMillis());
      this.groupMemberRepository.upsert(target);

      List<String> allUids = this.groupMemberRepository.listByGid(gid).stream().map(GroupMember::getUid).toList();
      String cid = Conversation.groupConversationId(gid);
      String desc = newRole == GroupMemberRole.ADMIN ? " 已被设为管理员" : " 已被取消管理员";
      this.emitSystemMessage(cid, callerUid, this.displayName(targetUid) + desc, allUids, System.currentTimeMillis());
      this.broadcastGroupUpdated(gid, cid, allUids, "ROLE_UPDATED");
      return this.toMemberVO(target);
   }

   @Override
   public GroupMemberVO updateMyGroupNickname(String gid, String nicknameInGroup, String callerUid) {
      this.requireActiveGroup(gid);
      GroupMember me = this.requireMember(gid, callerUid);
      me.setNicknameInGroup(nicknameInGroup == null ? "" : nicknameInGroup.trim());
      me.setUpdatedAt(System.currentTimeMillis());
      this.groupMemberRepository.upsert(me);
      return this.toMemberVO(me);
   }

   private void addMemberInternal(String gid, String uid, String inviterUid, long nowMs) {
      LocalDateTime now = LocalDateTime.now();
      this.groupMemberRepository.upsert(GroupMember.builder()
         .gid(gid).uid(uid).role(GroupMemberRole.MEMBER).invitedByUid(inviterUid).joinedAt(nowMs).updatedAt(nowMs).build());
      this.contactRepository.upsert(Contact.builder()
         .uid(uid).contactId(gid).contactType(UserContactEnum.GROUP)
         .status(ContactStatusEnum.NORMAL).createTime(now).updateTime(now).build());
      this.conversationRepository.addGroupParticipant(gid, uid, nowMs);
   }

   private Group requireActiveGroup(String gid) {
      Group group = this.groupRepository.findByGid(gid)
         .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Group not found"));
      if (group.getGroupStats() == GroupStatsEnum.DISBANDED) {
         throw new BusinessException(HttpStatus.GONE, "Group has been dissolved");
      }
      return group;
   }

   private GroupMember requireMember(String gid, String uid) {
      return this.groupMemberRepository.find(gid, uid)
         .orElseThrow(() -> new BusinessException(HttpStatus.FORBIDDEN, "You are not a member of this group"));
   }

   private GroupMember requireRoleAtLeast(String gid, String uid, GroupMemberRole minRole) {
      GroupMember m = this.requireMember(gid, uid);
      if (minRole == GroupMemberRole.OWNER && m.getRole() != GroupMemberRole.OWNER) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "Owner permission required");
      }
      if (minRole == GroupMemberRole.ADMIN && m.getRole() == GroupMemberRole.MEMBER) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "Admin or owner permission required");
      }
      return m;
   }

   private void emitSystemMessage(String cid, String senderUid, String text, List<String> participants, long nowMs) {
      ChatMessage draft = ChatMessage.builder()
         .conversationId(cid).clientMsgId("sys_" + UUID.randomUUID()).senderUid(senderUid)
         .msgType("SYSTEM").content(text).createdAt(nowMs).build();
      var res = this.messageRepository.appendMessageAtomic(draft, participants, text, List.of(), nowMs);
      if (!res.deduplicated()) {
         WsFrame frame = WsFrame.builder().type("NEW_MESSAGE").payload(res.message()).build();
         for (String uid : participants) {
            this.sessionRegistry.sendToUser(uid, frame);
         }
      }
   }

   private void broadcastGroupUpdated(String gid, String cid, List<String> memberUids, String reason) {
      WsFrame frame = WsFrame.builder().type("GROUP_UPDATED").payload(Map.of("gid", gid, "conversationId", cid, "reason", reason)).build();
      for (String uid : memberUids) {
         this.sessionRegistry.sendToUser(uid, frame);
      }
   }

   private void notifyAdminsJoinRequest(String gid, GroupJoinRequest req) {
      GroupJoinRequestVO vo = this.toJoinRequestVO(req);
      WsFrame frame = WsFrame.builder().type("GROUP_JOIN_REQUEST").payload(vo).build();
      for (GroupMember m : this.groupMemberRepository.listByGid(gid)) {
         if (m.getRole() == GroupMemberRole.OWNER || m.getRole() == GroupMemberRole.ADMIN) {
            this.sessionRegistry.sendToUser(m.getUid(), frame);
         }
      }
   }

   private String displayName(String uid) {
      return this.userRepository.findByUid(uid)
         .map(User::getNickName)
         .filter(n -> n != null && !n.isBlank())
         .orElse(uid);
   }

   private GroupDetailVO toDetailVO(Group g, int memberCount, GroupMemberRole myRole) {
      return GroupDetailVO.builder()
         .gid(g.getGid())
         .conversationId(Conversation.groupConversationId(g.getGid()))
         .groupName(g.getGroupName())
         .groupNotice(g.getGroupNotice())
         .ownerUid(g.getOwnerUid())
         .avatarUrl(g.getAvatarUrl())
         .privacyLevel(g.getPrivacyLevel())
         .groupStats(g.getGroupStats())
         .joinApprovalRequired(Boolean.TRUE.equals(g.getJoinApprovalRequired()))
         .maxMembers(g.getMaxMembers() == null ? 500 : g.getMaxMembers())
         .memberCount(memberCount)
         .myRole(myRole)
         .createdAt(g.getCreateTime() == null ? 0L : g.getCreateTime().toInstant(ZoneOffset.UTC).toEpochMilli())
         .updatedAt(g.getUpdateTime() == null ? 0L : g.getUpdateTime().toInstant(ZoneOffset.UTC).toEpochMilli())
         .build();
   }

   private GroupMemberVO toMemberVO(GroupMember m) {
      UserVO u = this.userRepository.findByUid(m.getUid()).map(user -> UserVO.of(user, this.sessionRegistry.isOnline(user.getUid()))).orElse(null);
      return GroupMemberVO.builder()
         .gid(m.getGid())
         .uid(m.getUid())
         .role(m.getRole())
         .nicknameInGroup(m.getNicknameInGroup())
         .invitedByUid(m.getInvitedByUid())
         .joinedAt(m.getJoinedAt())
         .user(u)
         .build();
   }

   private GroupJoinRequestVO toJoinRequestVO(GroupJoinRequest r) {
      Group g = this.groupRepository.findByGid(r.getGid()).orElse(null);
      UserVO applicant = this.userRepository.findByUid(r.getApplicantUid()).map(u -> UserVO.of(u, this.sessionRegistry.isOnline(u.getUid()))).orElse(null);
      UserVO inviter = r.getInviterUid() == null ? null : this.userRepository.findByUid(r.getInviterUid()).map(u -> UserVO.of(u, this.sessionRegistry.isOnline(u.getUid()))).orElse(null);
      return GroupJoinRequestVO.builder()
         .requestId(r.getRequestId())
         .gid(r.getGid())
         .groupName(g == null ? r.getGid() : g.getGroupName())
         .groupAvatarUrl(g == null ? null : g.getAvatarUrl())
         .applicantUid(r.getApplicantUid())
         .applicant(applicant)
         .inviterUid(r.getInviterUid())
         .inviter(inviter)
         .requestType(r.getRequestType())
         .reason(r.getReason())
         .status(r.getStatus())
         .operatorUid(r.getOperatorUid())
         .createdAt(r.getCreatedAt())
         .handledAt(r.getHandledAt())
         .build();
   }
}
