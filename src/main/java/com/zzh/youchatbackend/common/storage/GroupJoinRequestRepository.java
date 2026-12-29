package com.zzh.youchatbackend.common.storage;

import com.zzh.youchatbackend.module.chat.entity.po.GroupJoinRequest;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface GroupJoinRequestRepository {
   GroupJoinRequest save(GroupJoinRequest request);

   Optional<GroupJoinRequest> findById(String requestId);

   Optional<GroupJoinRequest> findPending(String gid, String applicantUid);

   List<GroupJoinRequest> listByGid(String gid);

   List<GroupJoinRequest> listPendingByGids(Collection<String> gids);

   GroupJoinRequest update(GroupJoinRequest request);
}
