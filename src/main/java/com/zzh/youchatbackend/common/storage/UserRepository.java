package com.zzh.youchatbackend.common.storage;

import com.zzh.youchatbackend.common.entity.po.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
   Optional<User> findByUid(String uid);

   Optional<User> findByEmail(String email);

   User save(User user);

   User update(User user);

   List<User> search(String keyword, int limit);

   List<User> findAll();
}
