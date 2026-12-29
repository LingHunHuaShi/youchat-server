package com.zzh.youchatbackend.module.chat.controller;

import com.zzh.youchatbackend.common.annotation.AuthFilter;
import com.zzh.youchatbackend.common.entity.vo.ResponseVO;
import com.zzh.youchatbackend.common.token.AuthContext;
import com.zzh.youchatbackend.module.chat.entity.po.ChatMessage;
import com.zzh.youchatbackend.module.chat.entity.po.UserConversation;
import com.zzh.youchatbackend.module.chat.entity.vo.ConversationVO;
import com.zzh.youchatbackend.module.chat.entity.vo.DirectConversationRequest;
import com.zzh.youchatbackend.module.chat.entity.vo.ReadReceiptRequest;
import com.zzh.youchatbackend.module.chat.entity.vo.SendMessageRequest;
import com.zzh.youchatbackend.module.chat.service.ChatService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/conversations"})
@Validated
public class ChatController {
   private final ChatService chatService;

   public ChatController(ChatService chatService) {
      this.chatService = chatService;
   }

   @GetMapping
   @AuthFilter
   public ResponseEntity<ResponseVO<List<ConversationVO>>> listConversations() {
      return ResponseEntity.ok(ResponseVO.success(this.chatService.listConversations(AuthContext.requireUid())));
   }

   @PostMapping({"/direct"})
   @AuthFilter
   public ResponseEntity<ResponseVO<ConversationVO>> openDirect(@Valid @RequestBody DirectConversationRequest request) {
      return ResponseEntity.ok(ResponseVO.success(this.chatService.openDirectConversation(AuthContext.requireUid(), request.getPeerUid())));
   }

   @GetMapping({"/{conversationId}/messages"})
   @AuthFilter
   public ResponseEntity<ResponseVO<List<ChatMessage>>> listMessages(
      @PathVariable("conversationId") String conversationId,
      @RequestParam(required = false) Long afterSeq,
      @RequestParam(required = false) Long beforeSeq,
      @RequestParam(defaultValue = "50") int limit
   ) {
      List<ChatMessage> messages = this.chatService.listMessages(AuthContext.requireUid(), conversationId, afterSeq, beforeSeq, limit);
      return ResponseEntity.ok(ResponseVO.success(messages));
   }

   @PostMapping({"/{conversationId}/messages"})
   @AuthFilter
   public ResponseEntity<ResponseVO<ChatMessage>> sendMessage(
      @PathVariable("conversationId") String conversationId, @Valid @RequestBody SendMessageRequest request
   ) {
      ChatMessage msg = this.chatService
         .sendDirectMessage(AuthContext.requireUid(), conversationId, request.getClientMsgId(), request.getContent(), request.getMsgType());
      return ResponseEntity.ok(ResponseVO.success(msg));
   }

   @PostMapping({"/{conversationId}/read"})
   @AuthFilter
   public ResponseEntity<ResponseVO<UserConversation>> markRead(
      @PathVariable("conversationId") String conversationId, @Valid @RequestBody ReadReceiptRequest request
   ) {
      UserConversation updated = this.chatService.markRead(AuthContext.requireUid(), conversationId, request.getReadSeq());
      return ResponseEntity.ok(ResponseVO.success(updated));
   }
}
