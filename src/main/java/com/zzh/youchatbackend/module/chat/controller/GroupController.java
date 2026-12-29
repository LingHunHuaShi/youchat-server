package com.zzh.youchatbackend.module.chat.controller;

import com.zzh.youchatbackend.common.annotation.AuthFilter;
import com.zzh.youchatbackend.common.entity.po.Group;
import com.zzh.youchatbackend.common.entity.vo.ResponseVO;
import com.zzh.youchatbackend.common.token.AuthContext;
import com.zzh.youchatbackend.module.chat.entity.vo.CreateGroupRequest;
import com.zzh.youchatbackend.module.chat.entity.vo.GroupDetailVO;
import com.zzh.youchatbackend.module.chat.entity.vo.GroupJoinRequestVO;
import com.zzh.youchatbackend.module.chat.entity.vo.GroupMemberVO;
import com.zzh.youchatbackend.module.chat.entity.vo.GroupVO;
import com.zzh.youchatbackend.module.chat.entity.vo.HandleGroupRequestBody;
import com.zzh.youchatbackend.module.chat.entity.vo.InviteGroupMembersRequest;
import com.zzh.youchatbackend.module.chat.entity.vo.JoinGroupRequestBody;
import com.zzh.youchatbackend.module.chat.entity.vo.TransferOwnerRequest;
import com.zzh.youchatbackend.module.chat.entity.vo.UpdateGroupMemberMeRequest;
import com.zzh.youchatbackend.module.chat.entity.vo.UpdateGroupRequest;
import com.zzh.youchatbackend.module.chat.entity.vo.UpdateMemberRoleRequest;
import com.zzh.youchatbackend.module.chat.service.GroupService;
import com.zzh.youchatbackend.module.media.controller.MediaController;
import com.zzh.youchatbackend.module.media.entity.vo.UpdateAvatarRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/groups"})
@Validated
public class GroupController {
   private final GroupService groupService;

   public GroupController(GroupService groupService) {
      this.groupService = groupService;
   }

   // Legacy multipart endpoints kept intact
   @PostMapping(consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
   @AuthFilter
   public ResponseEntity<ResponseVO<Group>> createGroup(@ModelAttribute GroupVO group) {
      return ResponseEntity.ok(ResponseVO.success(this.groupService.createGroup(group, AuthContext.requireUid())));
   }

   @PutMapping(consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
   @AuthFilter
   public ResponseEntity<ResponseVO<Group>> updateGroup(@ModelAttribute GroupVO group) {
      return ResponseEntity.ok(ResponseVO.success(this.groupService.updateGroup(group, AuthContext.requireUid())));
   }

   // P2 JSON endpoints
   @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE})
   @AuthFilter
   public ResponseEntity<ResponseVO<GroupDetailVO>> createGroupJson(
      @Valid @RequestBody CreateGroupRequest request, HttpServletRequest httpRequest
   ) {
      return ResponseEntity.ok(ResponseVO.success(
         this.groupService.createGroupJson(request, AuthContext.requireUid(), MediaController.resolveApiBaseUrl(httpRequest))
      ));
   }

   @GetMapping
   @AuthFilter
   public ResponseEntity<ResponseVO<List<GroupDetailVO>>> listMyGroups() {
      return ResponseEntity.ok(ResponseVO.success(this.groupService.listMyGroups(AuthContext.requireUid())));
   }

   @GetMapping({"/search"})
   @AuthFilter
   public ResponseEntity<ResponseVO<List<GroupDetailVO>>> searchGroups(
      @RequestParam("keyword") String keyword, @RequestParam(defaultValue = "20") int limit
   ) {
      return ResponseEntity.ok(ResponseVO.success(this.groupService.searchGroups(keyword, limit, AuthContext.requireUid())));
   }

   @GetMapping({"/requests/pending"})
   @AuthFilter
   public ResponseEntity<ResponseVO<List<GroupJoinRequestVO>>> listPendingRequests() {
      return ResponseEntity.ok(ResponseVO.success(this.groupService.listPendingRequestsForAdmin(AuthContext.requireUid())));
   }

   @GetMapping({"/{groupId}"})
   @AuthFilter
   public ResponseEntity<ResponseVO<GroupDetailVO>> getGroupById(@PathVariable("groupId") String groupId) {
      return ResponseEntity.ok(ResponseVO.success(this.groupService.getGroupDetail(groupId, AuthContext.requireUid())));
   }

   @PutMapping(value = {"/{groupId}"}, consumes = {MediaType.APPLICATION_JSON_VALUE})
   @AuthFilter
   public ResponseEntity<ResponseVO<GroupDetailVO>> updateGroupJson(
      @PathVariable("groupId") String groupId, @Valid @RequestBody UpdateGroupRequest request, HttpServletRequest httpRequest
   ) {
      return ResponseEntity.ok(ResponseVO.success(
         this.groupService.updateGroupJson(groupId, request, AuthContext.requireUid(), MediaController.resolveApiBaseUrl(httpRequest))
      ));
   }

   @PutMapping({"/{groupId}/avatar"})
   @AuthFilter
   public ResponseEntity<ResponseVO<GroupDetailVO>> updateGroupAvatar(
      @PathVariable("groupId") String groupId, @Valid @RequestBody UpdateAvatarRequest request, HttpServletRequest httpRequest
   ) {
      return ResponseEntity.ok(ResponseVO.success(
         this.groupService.updateGroupAvatar(groupId, request.getMediaId(), request.getAvatarUrl(), AuthContext.requireUid(), MediaController.resolveApiBaseUrl(httpRequest))
      ));
   }

   @DeleteMapping({"/{groupId}"})
   @AuthFilter
   public ResponseEntity<ResponseVO<String>> deleteGroup(@PathVariable("groupId") String groupId) {
      this.groupService.deleteGroup(groupId, AuthContext.requireUid());
      return ResponseEntity.ok(ResponseVO.success("success"));
   }

   @GetMapping({"/{groupId}/members"})
   @AuthFilter
   public ResponseEntity<ResponseVO<List<GroupMemberVO>>> listMembers(@PathVariable("groupId") String groupId) {
      return ResponseEntity.ok(ResponseVO.success(this.groupService.listMembers(groupId, AuthContext.requireUid())));
   }

   @PostMapping({"/{groupId}/invite"})
   @AuthFilter
   public ResponseEntity<ResponseVO<Map<String, Object>>> inviteMembers(
      @PathVariable("groupId") String groupId, @Valid @RequestBody InviteGroupMembersRequest request
   ) {
      return ResponseEntity.ok(ResponseVO.success(
         this.groupService.inviteMembers(groupId, request.getMemberUids(), request.getReason(), AuthContext.requireUid())
      ));
   }

   @PostMapping({"/{groupId}/join"})
   @AuthFilter
   public ResponseEntity<ResponseVO<Map<String, Object>>> joinGroup(
      @PathVariable("groupId") String groupId, @RequestBody(required = false) JoinGroupRequestBody request
   ) {
      String reason = request == null ? "" : request.getReason();
      return ResponseEntity.ok(ResponseVO.success(this.groupService.joinGroup(groupId, reason, AuthContext.requireUid())));
   }

   @GetMapping({"/{groupId}/requests"})
   @AuthFilter
   public ResponseEntity<ResponseVO<List<GroupJoinRequestVO>>> listGroupRequests(@PathVariable("groupId") String groupId) {
      return ResponseEntity.ok(ResponseVO.success(this.groupService.listGroupRequests(groupId, AuthContext.requireUid())));
   }

   @PostMapping({"/{groupId}/requests/{requestId}/handle"})
   @AuthFilter
   public ResponseEntity<ResponseVO<GroupJoinRequestVO>> handleJoinRequest(
      @PathVariable("groupId") String groupId,
      @PathVariable("requestId") String requestId,
      @Valid @RequestBody HandleGroupRequestBody request
   ) {
      return ResponseEntity.ok(ResponseVO.success(
         this.groupService.handleJoinRequest(groupId, requestId, request.getAction(), AuthContext.requireUid())
      ));
   }

   @DeleteMapping({"/{groupId}/members/{targetUid}"})
   @AuthFilter
   public ResponseEntity<ResponseVO<String>> kickMember(
      @PathVariable("groupId") String groupId, @PathVariable("targetUid") String targetUid
   ) {
      this.groupService.kickMember(groupId, targetUid, AuthContext.requireUid());
      return ResponseEntity.ok(ResponseVO.success("Member removed"));
   }

   @PostMapping({"/{groupId}/leave"})
   @AuthFilter
   public ResponseEntity<ResponseVO<String>> leaveGroup(@PathVariable("groupId") String groupId) {
      this.groupService.leaveGroup(groupId, AuthContext.requireUid());
      return ResponseEntity.ok(ResponseVO.success("Left group"));
   }

   @PostMapping({"/{groupId}/transfer"})
   @AuthFilter
   public ResponseEntity<ResponseVO<String>> transferOwner(
      @PathVariable("groupId") String groupId, @Valid @RequestBody TransferOwnerRequest request
   ) {
      this.groupService.transferOwner(groupId, request.getNewOwnerUid(), AuthContext.requireUid());
      return ResponseEntity.ok(ResponseVO.success("Ownership transferred"));
   }

   @PutMapping({"/{groupId}/members/{targetUid}/role"})
   @AuthFilter
   public ResponseEntity<ResponseVO<GroupMemberVO>> updateMemberRole(
      @PathVariable("groupId") String groupId,
      @PathVariable("targetUid") String targetUid,
      @Valid @RequestBody UpdateMemberRoleRequest request
   ) {
      return ResponseEntity.ok(ResponseVO.success(
         this.groupService.updateMemberRole(groupId, targetUid, request.getRole(), AuthContext.requireUid())
      ));
   }

   @PutMapping({"/{groupId}/members/me"})
   @AuthFilter
   public ResponseEntity<ResponseVO<GroupMemberVO>> updateMyNickname(
      @PathVariable("groupId") String groupId, @Valid @RequestBody UpdateGroupMemberMeRequest request
   ) {
      return ResponseEntity.ok(ResponseVO.success(
         this.groupService.updateMyGroupNickname(groupId, request.getNicknameInGroup(), AuthContext.requireUid())
      ));
   }

   @GetMapping(value = {"/{groupId}/cover"}, produces = {"image/png"})
   @AuthFilter
   public ResponseEntity<byte[]> getGroupCover(@PathVariable("groupId") String groupId) {
      return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(this.groupService.getGroupCover(groupId, AuthContext.requireUid(), false));
   }

   @GetMapping(value = {"/{groupId}/avatar"}, produces = {"image/png"})
   @AuthFilter
   public ResponseEntity<byte[]> getGroupAvatar(@PathVariable("groupId") String groupId) {
      return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(this.groupService.getGroupCover(groupId, AuthContext.requireUid(), true));
   }
}
