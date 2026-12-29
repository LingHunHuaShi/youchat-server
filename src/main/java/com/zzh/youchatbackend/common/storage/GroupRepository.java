package com.zzh.youchatbackend.common.storage;

import com.zzh.youchatbackend.common.entity.po.Group;
import com.zzh.youchatbackend.common.entity.query.GroupQuery;
import java.util.List;
import java.util.Optional;

public interface GroupRepository {
   Optional<Group> findByGid(String gid);

   List<Group> findByOwnerUid(String ownerUid);

   List<Group> findList(GroupQuery query);

   Group save(Group group);

   Group update(Group group);

   void deleteByGid(String gid);
}
