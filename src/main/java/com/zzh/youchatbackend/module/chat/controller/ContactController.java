package com.zzh.youchatbackend.module.chat.controller;

import com.zzh.youchatbackend.common.annotation.AuthFilter;
import com.zzh.youchatbackend.common.entity.vo.ResponseVO;
import com.zzh.youchatbackend.common.token.AuthContext;
import com.zzh.youchatbackend.module.chat.entity.vo.ContactApplyRequest;
import com.zzh.youchatbackend.module.chat.entity.vo.ContactApplyVO;
import com.zzh.youchatbackend.module.chat.entity.vo.ContactVO;
import com.zzh.youchatbackend.module.chat.entity.vo.HandleApplyRequest;
import com.zzh.youchatbackend.module.chat.service.ContactService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/contacts"})
@Validated
public class ContactController {
   private final ContactService contactService;

   public ContactController(ContactService contactService) {
      this.contactService = contactService;
   }

   @GetMapping
   @AuthFilter
   public ResponseEntity<ResponseVO<List<ContactVO>>> listFriends() {
      return ResponseEntity.ok(ResponseVO.success(this.contactService.listFriends(AuthContext.requireUid())));
   }

   @PostMapping({"/apply"})
   @AuthFilter
   public ResponseEntity<ResponseVO<ContactApplyVO>> applyFriend(@Valid @RequestBody ContactApplyRequest request) {
      ContactApplyVO vo = this.contactService.applyFriend(AuthContext.requireUid(), request.getTargetUid(), request.getApplyInfo());
      return ResponseEntity.ok(ResponseVO.success(vo));
   }

   @GetMapping({"/applies"})
   @AuthFilter
   public ResponseEntity<ResponseVO<Map<String, List<ContactApplyVO>>>> listApplies() {
      return ResponseEntity.ok(ResponseVO.success(this.contactService.listApplies(AuthContext.requireUid())));
   }

   @PostMapping({"/applies/{applyId}/handle"})
   @AuthFilter
   public ResponseEntity<ResponseVO<ContactApplyVO>> handleApply(@PathVariable("applyId") long applyId, @Valid @RequestBody HandleApplyRequest request) {
      ContactApplyVO vo = this.contactService.handleApply(AuthContext.requireUid(), applyId, request.getAction());
      return ResponseEntity.ok(ResponseVO.success(vo));
   }

   @DeleteMapping({"/{contactUid}"})
   @AuthFilter
   public ResponseEntity<ResponseVO<String>> deleteFriend(@PathVariable("contactUid") String contactUid) {
      this.contactService.deleteFriend(AuthContext.requireUid(), contactUid);
      return ResponseEntity.ok(ResponseVO.success("Friend removed"));
   }
}
