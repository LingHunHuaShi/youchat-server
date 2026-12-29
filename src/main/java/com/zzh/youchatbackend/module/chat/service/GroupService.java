package com.zzh.youchatbackend.module.chat.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zzh.youchatbackend.common.entity.po.Group;
import com.zzh.youchatbackend.common.entity.query.GroupQuery;
import com.zzh.youchatbackend.module.chat.entity.vo.CreateGroupRequest;
import com.zzh.youchatbackend.module.chat.entity.vo.GroupDetailVO;
import com.zzh.youchatbackend.module.chat.entity.vo.GroupJoinRequestVO;
import com.zzh.youchatbackend.module.chat.entity.vo.GroupMemberVO;
import com.zzh.youchatbackend.module.chat.entity.vo.GroupVO;
import com.zzh.youchatbackend.module.chat.entity.vo.UpdateGroupRequest;
import java.util.List;
import java.util.Map;

public interface GroupService {
   List<Group> getGroupList(GroupQuery groupQuery);

   Page<Group> getPagedGroupList(GroupQuery groupQuery, Integer pageNum, Integer pageSize);

   Group createGroup(GroupVO groupVO, String callerUid);

   Group updateGroup(GroupVO groupVO, String callerUid);

   void deleteGroup(String groupId, String callerUid);

   byte[] getGroupCover(String groupId, String callerUid, boolean isAvatar);

   // P2 full group lifecycle
   GroupDetailVO createGroupJson(CreateGroupRequest req, String callerUid, String apiBaseUrl);

   List<GroupDetailVO> listMyGroups(String callerUid);

   List<GroupDetailVO> searchGroups(String keyword, int limit, String callerUid);

   GroupDetailVO getGroupDetail(String gid, String callerUid);

   GroupDetailVO updateGroupJson(String gid, UpdateGroupRequest req, String callerUid, String apiBaseUrl);

   GroupDetailVO updateGroupAvatar(String gid, String mediaId, String avatarUrl, String callerUid, String apiBaseUrl);

   List<GroupMemberVO> listMembers(String gid, String callerUid);

   Map<String, Object> inviteMembers(String gid, List<String> memberUids, String reason, String callerUid);

   Map<String, Object> joinGroup(String gid, String reason, String callerUid);

   List<GroupJoinRequestVO> listGroupRequests(String gid, String callerUid);

   List<GroupJoinRequestVO> listPendingRequestsForAdmin(String callerUid);

   GroupJoinRequestVO handleJoinRequest(String gid, String requestId, String action, String callerUid);

   void kickMember(String gid, String targetUid, String callerUid);

   void leaveGroup(String gid, String callerUid);

   void transferOwner(String gid, String newOwnerUid, String callerUid);

   GroupMemberVO updateMemberRole(String gid, String targetUid, String roleRaw, String callerUid);

   GroupMemberVO updateMyGroupNickname(String gid, String nicknameInGroup, String callerUid);
}
