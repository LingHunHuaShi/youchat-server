package com.zzh.youchatbackend.module.chat.controller;

import com.zzh.youchatbackend.common.annotation.AuthFilter;
import com.zzh.youchatbackend.common.entity.vo.ResponseVO;
import com.zzh.youchatbackend.common.token.AuthContext;
import com.zzh.youchatbackend.module.chat.entity.po.ChatMessage;
import com.zzh.youchatbackend.module.chat.entity.po.UserConversation;
import com.zzh.youchatbackend.module.chat.entity.vo.ConversationVO;
import com.zzh.youchatbackend.module.chat.entity.vo.DirectConversationRequest;
import com.zzh.youchatbackend.module.chat.entity.vo.ForwardMessagesRequest;
import com.zzh.youchatbackend.module.chat.entity.vo.MessageReadReceiptVO;
import com.zzh.youchatbackend.module.chat.entity.vo.PinConversationRequest;
import com.zzh.youchatbackend.module.chat.entity.vo.ReadReceiptRequest;
import com.zzh.youchatbackend.module.chat.entity.vo.SendMessageRequest;
import com.zzh.youchatbackend.module.chat.service.ChatService;
import com.zzh.youchatbackend.module.media.controller.MediaController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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

   @PostMapping({"/forward"})
   @AuthFilter
   public ResponseEntity<ResponseVO<List<ChatMessage>>> forwardMessages(
      @Valid @RequestBody ForwardMessagesRequest request, HttpServletRequest httpRequest
   ) {
      return ResponseEntity.ok(ResponseVO.success(
         this.chatService.forwardMessages(AuthContext.requireUid(), request, MediaController.resolveApiBaseUrl(httpRequest))
      ));
   }

   @GetMapping({"/{conversationId}/messages"})
   @AuthFilter
   public ResponseEntity<ResponseVO<List<ChatMessage>>> listMessages(
      @PathVariable("conversationId") String conversationId,
      @RequestParam(required = false) Long afterSeq,
      @RequestParam(required = false) Long beforeSeq,
      @RequestParam(defaultValue = "50") int limit
   ) {
      return ResponseEntity.ok(ResponseVO.success(
         this.chatService.listMessages(AuthContext.requireUid(), conversationId, afterSeq, beforeSeq, limit)
      ));
   }

   @PostMapping({"/{conversationId}/messages"})
   @AuthFilter
   public ResponseEntity<ResponseVO<ChatMessage>> sendMessage(
      @PathVariable("conversationId") String conversationId,
      @Valid @RequestBody SendMessageRequest request,
      HttpServletRequest httpRequest
   ) {
      ChatMessage msg = this.chatService.sendMessage(
         AuthContext.requireUid(), conversationId, request, MediaController.resolveApiBaseUrl(httpRequest)
      );
      return ResponseEntity.ok(ResponseVO.success(msg));
   }

   @PostMapping({"/{conversationId}/messages/{msgId}/recall"})
   @AuthFilter
   public ResponseEntity<ResponseVO<ChatMessage>> recallMessage(
      @PathVariable("conversationId") String conversationId, @PathVariable("msgId") String msgId
   ) {
      return ResponseEntity.ok(ResponseVO.success(this.chatService.recallMessage(AuthContext.requireUid(), conversationId, msgId)));
   }

   @GetMapping({"/{conversationId}/messages/{seq}/readers"})
   @AuthFilter
   public ResponseEntity<ResponseVO<MessageReadReceiptVO>> getMessageReaders(
      @PathVariable("conversationId") String conversationId, @PathVariable("seq") long seq
   ) {
      return ResponseEntity.ok(ResponseVO.success(this.chatService.getMessageReaders(AuthContext.requireUid(), conversationId, seq)));
   }

   @GetMapping({"/{conversationId}/read-state"})
   @AuthFilter
   public ResponseEntity<ResponseVO<Map<String, Long>>> getReadState(@PathVariable("conversationId") String conversationId) {
      return ResponseEntity.ok(ResponseVO.success(this.chatService.getReadState(AuthContext.requireUid(), conversationId)));
   }

   @PostMapping({"/{conversationId}/read"})
   @AuthFilter
   public ResponseEntity<ResponseVO<UserConversation>> markRead(
      @PathVariable("conversationId") String conversationId, @Valid @RequestBody ReadReceiptRequest request
   ) {
      return ResponseEntity.ok(ResponseVO.success(this.chatService.markRead(AuthContext.requireUid(), conversationId, request.getReadSeq())));
   }

   @PutMapping({"/{conversationId}/pin"})
   @AuthFilter
   public ResponseEntity<ResponseVO<ConversationVO>> pinConversation(
      @PathVariable("conversationId") String conversationId, @RequestBody PinConversationRequest request
   ) {
      return ResponseEntity.ok(ResponseVO.success(this.chatService.setPinned(AuthContext.requireUid(), conversationId, request.isPinned())));
   }

   @PostMapping({"/{conversationId}/clear"})
   @AuthFilter
   public ResponseEntity<ResponseVO<ConversationVO>> clearHistory(@PathVariable("conversationId") String conversationId) {
      return ResponseEntity.ok(ResponseVO.success(this.chatService.clearHistory(AuthContext.requireUid(), conversationId)));
   }

   @DeleteMapping({"/{conversationId}"})
   @AuthFilter
   public ResponseEntity<ResponseVO<String>> deleteConversation(
      @PathVariable("conversationId") String conversationId,
      @RequestParam(defaultValue = "false") boolean clearHistory
   ) {
      this.chatService.deleteConversation(AuthContext.requireUid(), conversationId, clearHistory);
      return ResponseEntity.ok(ResponseVO.success("Conversation removed"));
   }
}
