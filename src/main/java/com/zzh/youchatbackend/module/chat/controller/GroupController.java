package com.zzh.youchatbackend.module.chat.controller;

import com.zzh.youchatbackend.common.annotation.AuthFilter;
import com.zzh.youchatbackend.common.entity.po.Group;
import com.zzh.youchatbackend.common.entity.query.GroupQuery;
import com.zzh.youchatbackend.common.entity.vo.ResponseVO;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.token.AuthContext;
import com.zzh.youchatbackend.module.chat.entity.vo.GroupVO;
import com.zzh.youchatbackend.module.chat.service.GroupService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/groups"})
@Validated
public class GroupController {
   private final GroupService groupService;

   public GroupController(GroupService groupService) {
      this.groupService = groupService;
   }

   @PostMapping(
      consumes = {"multipart/form-data"}
   )
   @AuthFilter
   public ResponseEntity<ResponseVO<Group>> createGroup(@ModelAttribute GroupVO group) {
      Group newGroup = this.groupService.createGroup(group, AuthContext.requireUid());
      return ResponseEntity.ok(ResponseVO.success(newGroup));
   }

   @PutMapping(
      consumes = {"multipart/form-data"}
   )
   @AuthFilter
   public ResponseEntity<ResponseVO<Group>> updateGroup(@ModelAttribute GroupVO group) {
      Group updatedGroup = this.groupService.updateGroup(group, AuthContext.requireUid());
      return ResponseEntity.ok(ResponseVO.success(updatedGroup));
   }

   @DeleteMapping({"/{groupId}"})
   @AuthFilter
   public ResponseEntity<ResponseVO<String>> deleteGroup(@PathVariable("groupId") String groupId) {
      this.groupService.deleteGroup(groupId, AuthContext.requireUid());
      return ResponseEntity.ok(ResponseVO.success("success"));
   }

   @GetMapping({"/{groupId}"})
   @AuthFilter
   public ResponseEntity<ResponseVO<Group>> getGroupById(@PathVariable("groupId") String groupId) {
      List<Group> groups = this.groupService.getGroupList(GroupQuery.builder().gid(groupId).build());
      if (groups.isEmpty()) {
         throw new BusinessException(HttpStatus.NOT_FOUND, "Group not found");
      } else {
         return ResponseEntity.ok(ResponseVO.success(groups.get(0)));
      }
   }

   @GetMapping(
      value = {"/{groupId}/cover"},
      produces = {"image/png"}
   )
   @AuthFilter
   public ResponseEntity<byte[]> getGroupCover(@PathVariable("groupId") String groupId) {
      byte[] bytes = this.groupService.getGroupCover(groupId, AuthContext.requireUid(), false);
      return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(bytes);
   }

   @GetMapping(
      value = {"/{groupId}/avatar"},
      produces = {"image/png"}
   )
   @AuthFilter
   public ResponseEntity<byte[]> getGroupAvatar(@PathVariable("groupId") String groupId) {
      byte[] bytes = this.groupService.getGroupCover(groupId, AuthContext.requireUid(), true);
      return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(bytes);
   }
}
