package com.zzh.youchatbackend.module.push.controller;

import com.zzh.youchatbackend.common.annotation.AuthFilter;
import com.zzh.youchatbackend.common.entity.vo.ResponseVO;
import com.zzh.youchatbackend.common.token.AuthContext;
import com.zzh.youchatbackend.module.push.entity.vo.MuteConversationRequest;
import com.zzh.youchatbackend.module.push.entity.vo.PushDeviceVO;
import com.zzh.youchatbackend.module.push.entity.vo.PushSettingsVO;
import com.zzh.youchatbackend.module.push.entity.vo.PushTestResultVO;
import com.zzh.youchatbackend.module.push.entity.vo.RegisterDeviceRequest;
import com.zzh.youchatbackend.module.push.entity.vo.UnregisterDeviceRequest;
import com.zzh.youchatbackend.module.push.entity.vo.UpdatePushSettingsRequest;
import com.zzh.youchatbackend.module.push.service.PushService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/push"})
@Validated
public class PushController {
   private final PushService pushService;

   public PushController(PushService pushService) {
      this.pushService = pushService;
   }

   @PostMapping({"/devices"})
   @AuthFilter
   public ResponseEntity<ResponseVO<PushDeviceVO>> registerDevice(@Valid @RequestBody RegisterDeviceRequest request) {
      PushDeviceVO vo = this.pushService.registerDevice(AuthContext.requireUid(), request);
      return ResponseEntity.ok(ResponseVO.success(vo));
   }

   @PostMapping({"/devices/unregister"})
   @AuthFilter
   public ResponseEntity<ResponseVO<String>> unregisterDevice(@Valid @RequestBody UnregisterDeviceRequest request) {
      this.pushService.unregisterDevice(AuthContext.requireUid(), request.getProvider(), request.getToken());
      return ResponseEntity.ok(ResponseVO.success("OK"));
   }

   @GetMapping({"/settings"})
   @AuthFilter
   public ResponseEntity<ResponseVO<PushSettingsVO>> getSettings() {
      return ResponseEntity.ok(ResponseVO.success(this.pushService.getSettings(AuthContext.requireUid())));
   }

   @PutMapping({"/settings"})
   @AuthFilter
   public ResponseEntity<ResponseVO<PushSettingsVO>> updateSettings(@Valid @RequestBody UpdatePushSettingsRequest request) {
      return ResponseEntity.ok(ResponseVO.success(this.pushService.updateSettings(AuthContext.requireUid(), request)));
   }

   @PutMapping({"/conversations/{conversationId}/mute"})
   @AuthFilter
   public ResponseEntity<ResponseVO<PushSettingsVO>> setConversationMuted(
      @PathVariable("conversationId") String conversationId,
      @Valid @RequestBody MuteConversationRequest request
   ) {
      PushSettingsVO vo = this.pushService.setConversationMuted(AuthContext.requireUid(), conversationId, request.getMuted());
      return ResponseEntity.ok(ResponseVO.success(vo));
   }

   @PostMapping({"/test"})
   @AuthFilter
   public ResponseEntity<ResponseVO<PushTestResultVO>> sendTestPush() {
      return ResponseEntity.ok(ResponseVO.success(this.pushService.sendTestPush(AuthContext.requireUid())));
   }
}
