package com.zzh.youchatbackend.common.storage.firestore;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.WriteBatch;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.GroupMemberRepository;
import com.zzh.youchatbackend.module.chat.entity.enums.GroupMemberRole;
import com.zzh.youchatbackend.module.chat.entity.po.GroupMember;
import java.util.ArrayList;
import java.util.Comparator;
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
public class FirestoreGroupMemberRepository implements GroupMemberRepository {
   static final String COLLECTION = "group_members";
   private final Firestore firestore;

   public FirestoreGroupMemberRepository(Firestore firestore) {
      this.firestore = firestore;
   }

   private String docId(String gid, String uid) {
      return FirestoreSupport.safeDocId(gid + "_" + uid);
   }

   @Override
   public Optional<GroupMember> find(String gid, String uid) {
      if (gid == null || uid == null) {
         return Optional.empty();
      }
      try {
         DocumentSnapshot doc = this.firestore.collection(COLLECTION).document(this.docId(gid, uid)).get().get();
         return doc.exists() && doc.getData() != null ? Optional.of(toMember(doc.getData())) : Optional.empty();
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("find", e);
      }
   }

   @Override
   public List<GroupMember> listByGid(String gid) {
      try {
         List<QueryDocumentSnapshot> docs = this.firestore.collection(COLLECTION).whereEqualTo("gid", gid).get().get().getDocuments();
         List<GroupMember> list = new ArrayList<>(docs.size());
         for (QueryDocumentSnapshot doc : docs) {
            list.add(toMember(doc.getData()));
         }
         list.sort(Comparator.comparingInt((GroupMember m) -> roleRank(m.getRole())).thenComparingLong(GroupMember::getJoinedAt));
         return list;
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("listByGid", e);
      }
   }

   @Override
   public List<GroupMember> listByUid(String uid) {
      try {
         List<QueryDocumentSnapshot> docs = this.firestore.collection(COLLECTION).whereEqualTo("uid", uid).get().get().getDocuments();
         List<GroupMember> list = new ArrayList<>(docs.size());
         for (QueryDocumentSnapshot doc : docs) {
            list.add(toMember(doc.getData()));
         }
         return list;
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("listByUid", e);
      }
   }

   @Override
   public GroupMember upsert(GroupMember member) {
      try {
         Map<String, Object> map = new HashMap<>();
         map.put("gid", member.getGid());
         map.put("uid", member.getUid());
         map.put("role", (member.getRole() == null ? GroupMemberRole.MEMBER : member.getRole()).name());
         map.put("nicknameInGroup", member.getNicknameInGroup());
         map.put("invitedByUid", member.getInvitedByUid());
         map.put("joinedAt", member.getJoinedAt());
         map.put("updatedAt", member.getUpdatedAt());
         this.firestore.collection(COLLECTION).document(this.docId(member.getGid(), member.getUid())).set(map).get();
         return member;
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("upsert", e);
      }
   }

   @Override
   public void delete(String gid, String uid) {
      try {
         this.firestore.collection(COLLECTION).document(this.docId(gid, uid)).delete().get();
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("delete", e);
      }
   }

   @Override
   public void deleteAllByGid(String gid) {
      try {
         List<QueryDocumentSnapshot> docs = this.firestore.collection(COLLECTION).whereEqualTo("gid", gid).get().get().getDocuments();
         for (int i = 0; i < docs.size(); i += 400) {
            WriteBatch batch = this.firestore.batch();
            int end = Math.min(i + 400, docs.size());
            for (int j = i; j < end; j++) {
               batch.delete(docs.get(j).getReference());
            }
            batch.commit().get();
         }
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("deleteAllByGid", e);
      }
   }

   private static int roleRank(GroupMemberRole role) {
      if (role == GroupMemberRole.OWNER) {
         return 0;
      } else if (role == GroupMemberRole.ADMIN) {
         return 1;
      }
      return 2;
   }

   private static GroupMember toMember(Map<String, Object> data) {
      String r = FirestoreSupport.getString(data, "role");
      return GroupMember.builder()
         .gid(FirestoreSupport.getString(data, "gid"))
         .uid(FirestoreSupport.getString(data, "uid"))
         .role(r == null ? GroupMemberRole.MEMBER : GroupMemberRole.valueOf(r))
         .nicknameInGroup(FirestoreSupport.getString(data, "nicknameInGroup"))
         .invitedByUid(FirestoreSupport.getString(data, "invitedByUid"))
         .joinedAt(FirestoreSupport.getLong(data, "joinedAt", 0L))
         .updatedAt(FirestoreSupport.getLong(data, "updatedAt", 0L))
         .build();
   }

   private BusinessException error(String op, Exception e) {
      if (e instanceof InterruptedException) {
         Thread.currentThread().interrupt();
      }
      return new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Firestore error during groupMember " + op, e);
   }
}
