package com.zzh.youchatbackend.module.auth.service;

import com.zzh.youchatbackend.module.auth.entity.vo.LoginVO;
import com.zzh.youchatbackend.module.auth.entity.vo.RegisterVO;
import com.zzh.youchatbackend.module.auth.entity.vo.UserTokenVO;
import com.zzh.youchatbackend.module.common.entity.vo.UserVO;
import java.util.Map;

public interface AuthService {
   Map<String, String> getCaptcha(String clientIp);

   String register(RegisterVO registerVO, String clientIp);

   UserTokenVO login(LoginVO loginVO, String clientIp);

   default UserTokenVO refresh(String refreshToken) {
      return this.refresh(refreshToken, null);
   }

   UserTokenVO refresh(String refreshToken, String deviceId);

   String logout(String refreshToken);

   UserVO getCurrentUser();
}
