package com.zzh.youchatbackend.module.common.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zzh.youchatbackend.common.entity.po.User;
import com.zzh.youchatbackend.common.entity.query.UserQuery;
import com.zzh.youchatbackend.module.common.entity.vo.ChangePasswordRequest;
import com.zzh.youchatbackend.module.common.entity.vo.UpdateProfileRequest;
import com.zzh.youchatbackend.module.common.entity.vo.UserVO;
import java.util.List;

public interface UserService {
   Page<UserVO> getPagedUserList(UserQuery userQuery, Integer pageNum, Integer pageSize);

   List<User> getUserList(UserQuery userQuery);

   User getUser(UserQuery userQuery);

   UserVO getUserVOByUid(String uid);

   List<UserVO> searchUsers(String keyword, int limit);

   UserVO updateProfile(String uid, UpdateProfileRequest request);

   UserVO updateAvatar(String uid, String mediaId, String avatarUrl, String apiBaseUrl);

   void changePassword(String uid, ChangePasswordRequest request);
}
