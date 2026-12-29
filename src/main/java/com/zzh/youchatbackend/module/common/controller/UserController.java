package com.zzh.youchatbackend.module.common.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zzh.youchatbackend.common.annotation.AuthFilter;
import com.zzh.youchatbackend.common.entity.query.UserQuery;
import com.zzh.youchatbackend.common.entity.vo.ResponseVO;
import com.zzh.youchatbackend.common.token.AuthContext;
import com.zzh.youchatbackend.module.common.entity.vo.ChangePasswordRequest;
import com.zzh.youchatbackend.module.common.entity.vo.UpdateProfileRequest;
import com.zzh.youchatbackend.module.common.entity.vo.UserVO;
import com.zzh.youchatbackend.module.common.service.UserService;
import com.zzh.youchatbackend.module.media.controller.MediaController;
import com.zzh.youchatbackend.module.media.entity.vo.UpdateAvatarRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/users"})
@Validated
public class UserController {
   private final UserService userService;

   public UserController(UserService userService) {
      this.userService = userService;
   }

   @GetMapping
   @AuthFilter(checkAdmin = true)
   public ResponseEntity<ResponseVO<Page<UserVO>>> queryUser(
      @RequestParam(required = false) String uid,
      @RequestParam(required = false) String email,
      @RequestParam(required = false) String nickName,
      @RequestParam(defaultValue = "1") Integer pageNum,
      @RequestParam(defaultValue = "10") Integer pageSize
   ) {
      UserQuery query = UserQuery.builder().uid(uid).emailFuzzy(email).nickNameFuzzy(nickName).build();
      return ResponseEntity.ok(ResponseVO.success(this.userService.getPagedUserList(query, pageNum, pageSize)));
   }

   @GetMapping({"/search"})
   @AuthFilter
   public ResponseEntity<ResponseVO<List<UserVO>>> searchUsers(@RequestParam("keyword") String keyword, @RequestParam(defaultValue = "20") int limit) {
      return ResponseEntity.ok(ResponseVO.success(this.userService.searchUsers(keyword, limit)));
   }

   @GetMapping({"/{uid}"})
   @AuthFilter
   public ResponseEntity<ResponseVO<UserVO>> queryUserVOByUid(@PathVariable("uid") String uid) {
      return ResponseEntity.ok(ResponseVO.success(this.userService.getUserVOByUid(uid)));
   }

   @PutMapping({"/me"})
   @AuthFilter
   public ResponseEntity<ResponseVO<UserVO>> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
      return ResponseEntity.ok(ResponseVO.success(this.userService.updateProfile(AuthContext.requireUid(), request)));
   }

   @PutMapping({"/me/avatar"})
   @AuthFilter
   public ResponseEntity<ResponseVO<UserVO>> updateAvatar(
      @Valid @RequestBody UpdateAvatarRequest request, HttpServletRequest httpRequest
   ) {
      String baseUrl = MediaController.resolveApiBaseUrl(httpRequest);
      return ResponseEntity.ok(ResponseVO.success(
         this.userService.updateAvatar(AuthContext.requireUid(), request.getMediaId(), request.getAvatarUrl(), baseUrl)
      ));
   }

   @PutMapping({"/me/password"})
   @AuthFilter
   public ResponseEntity<ResponseVO<String>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
      this.userService.changePassword(AuthContext.requireUid(), request);
      return ResponseEntity.ok(ResponseVO.success("Password updated"));
   }
}
