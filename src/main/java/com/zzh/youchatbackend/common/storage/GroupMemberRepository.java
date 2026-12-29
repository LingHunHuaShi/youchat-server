package com.zzh.youchatbackend.common.storage;

import com.zzh.youchatbackend.module.chat.entity.po.GroupMember;
import java.util.List;
import java.util.Optional;

public interface GroupMemberRepository {
   Optional<GroupMember> find(String gid, String uid);

   List<GroupMember> listByGid(String gid);

   List<GroupMember> listByUid(String uid);

   GroupMember upsert(GroupMember member);

   void delete(String gid, String uid);

   void deleteAllByGid(String gid);
}
