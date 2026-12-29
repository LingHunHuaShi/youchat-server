package com.zzh.youchatbackend.common.storage.firestore;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.zzh.youchatbackend.common.entity.enums.GroupStatsEnum;
import com.zzh.youchatbackend.common.entity.enums.PrivacyLevelEnum;
import com.zzh.youchatbackend.common.entity.po.Group;
import com.zzh.youchatbackend.common.entity.query.GroupQuery;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.GroupRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = {"youchat.storage.type"}, havingValue = "firestore", matchIfMissing = true)
public class FirestoreGroupRepository implements GroupRepository {
   static final String COLLECTION = "groups";
   private final Firestore firestore;

   public FirestoreGroupRepository(Firestore firestore) {
      this.firestore = firestore;
   }

   @Override
   public Optional<Group> findByGid(String gid) {
      if (gid != null && !gid.isBlank()) {
         try {
            DocumentSnapshot doc = this.firestore.collection(COLLECTION).document(gid).get().get();
            return doc.exists() && doc.getData() != null ? Optional.of(this.toGroup(doc.getData())) : Optional.empty();
         } catch (ExecutionException | InterruptedException var3) {
            throw this.error("findByGid", var3);
         }
      } else {
         return Optional.empty();
      }
   }

   @Override
   public List<Group> findByOwnerUid(String ownerUid) {
      try {
         List<QueryDocumentSnapshot> docs = this.firestore.collection(COLLECTION).whereEqualTo("ownerUid", ownerUid).get().get().getDocuments();
         List<Group> result = new ArrayList<>(docs.size());
         for (QueryDocumentSnapshot doc : docs) {
            result.add(this.toGroup(doc.getData()));
         }
         return result;
      } catch (ExecutionException | InterruptedException var6) {
         throw this.error("findByOwnerUid", var6);
      }
   }

   @Override
   public List<Group> findList(GroupQuery query) {
      if (query == null) {
         return this.findAll();
      } else if (query.getGid() != null) {
         return this.findByGid(query.getGid())
            .stream()
            .filter(g -> query.getGroupName() == null || query.getGroupName().equals(g.getGroupName()))
            .filter(g -> query.getOwnerUid() == null || query.getOwnerUid().equals(g.getOwnerUid()))
            .toList();
      } else {
         return query.getOwnerUid() != null
            ? this.findByOwnerUid(query.getOwnerUid())
               .stream()
               .filter(g -> query.getGroupName() == null || query.getGroupName().equals(g.getGroupName()))
               .toList()
            : this.findAll().stream().filter(g -> query.getGroupName() == null || query.getGroupName().equals(g.getGroupName())).toList();
      }
   }

   private List<Group> findAll() {
      try {
         List<QueryDocumentSnapshot> docs = this.firestore.collection(COLLECTION).limit(200).get().get().getDocuments();
         List<Group> result = new ArrayList<>(docs.size());
         for (QueryDocumentSnapshot doc : docs) {
            result.add(this.toGroup(doc.getData()));
         }
         return result;
      } catch (ExecutionException | InterruptedException var5) {
         throw this.error("findAll", var5);
      }
   }

   @Override
   public Group save(Group group) {
      try {
         this.firestore.collection(COLLECTION).document(group.getGid()).set(this.toMap(group)).get();
         return group;
      } catch (ExecutionException | InterruptedException var3) {
         throw this.error("save", var3);
      }
   }

   @Override
   public Group update(Group group) {
      return this.save(group);
   }

   @Override
   public void deleteByGid(String gid) {
      try {
         this.firestore.collection(COLLECTION).document(gid).delete().get();
      } catch (ExecutionException | InterruptedException var3) {
         throw this.error("deleteByGid", var3);
      }
   }

   private Map<String, Object> toMap(Group g) {
      Map<String, Object> map = new HashMap<>();
      map.put("gid", g.getGid());
      map.put("groupName", g.getGroupName());
      map.put("groupNotice", g.getGroupNotice());
      map.put("ownerUid", g.getOwnerUid());
      map.put("privacyLevel", (g.getPrivacyLevel() == null ? PrivacyLevelEnum.LEVEL_1 : g.getPrivacyLevel()).name());
      map.put("groupStats", (g.getGroupStats() == null ? GroupStatsEnum.NORMAL : g.getGroupStats()).name());
      map.put("createTime", FirestoreSupport.toEpochMillis(g.getCreateTime()));
      map.put("updateTime", FirestoreSupport.toEpochMillis(g.getUpdateTime()));
      map.put("avatarUrl", g.getAvatarUrl());
      map.put("avatarMediaId", g.getAvatarMediaId());
      map.put("maxMembers", g.getMaxMembers() == null ? 500 : g.getMaxMembers());
      map.put("joinApprovalRequired", Boolean.TRUE.equals(g.getJoinApprovalRequired()));
      return map;
   }

   private Group toGroup(Map<String, Object> data) {
      String p = FirestoreSupport.getString(data, "privacyLevel");
      String s = FirestoreSupport.getString(data, "groupStats");
      return Group.builder()
         .gid(FirestoreSupport.getString(data, "gid"))
         .groupName(FirestoreSupport.getString(data, "groupName"))
         .groupNotice(FirestoreSupport.getString(data, "groupNotice"))
         .ownerUid(FirestoreSupport.getString(data, "ownerUid"))
         .privacyLevel(p == null ? PrivacyLevelEnum.LEVEL_1 : PrivacyLevelEnum.valueOf(p))
         .groupStats(s == null ? GroupStatsEnum.NORMAL : GroupStatsEnum.valueOf(s))
         .createTime(FirestoreSupport.fromEpochMillis(data.get("createTime")))
         .updateTime(FirestoreSupport.fromEpochMillis(data.get("updateTime")))
         .avatarUrl(FirestoreSupport.getString(data, "avatarUrl"))
         .avatarMediaId(FirestoreSupport.getString(data, "avatarMediaId"))
         .maxMembers(FirestoreSupport.getInt(data, "maxMembers", 500))
         .joinApprovalRequired(FirestoreSupport.getBoolean(data, "joinApprovalRequired", false))
         .build();
   }

   private BusinessException error(String op, Exception e) {
      if (e instanceof InterruptedException) {
         Thread.currentThread().interrupt();
      }
      return new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Firestore error during group " + op, e);
   }
}
