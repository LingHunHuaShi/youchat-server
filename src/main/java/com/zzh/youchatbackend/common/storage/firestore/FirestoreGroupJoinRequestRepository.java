package com.zzh.youchatbackend.common.storage.firestore;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.GroupJoinRequestRepository;
import com.zzh.youchatbackend.module.chat.entity.po.GroupJoinRequest;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = {"youchat.storage.type"}, havingValue = "firestore", matchIfMissing = true)
public class FirestoreGroupJoinRequestRepository implements GroupJoinRequestRepository {
   static final String COLLECTION = "group_join_requests";
   private final Firestore firestore;

   public FirestoreGroupJoinRequestRepository(Firestore firestore) {
      this.firestore = firestore;
   }

   @Override
   public GroupJoinRequest save(GroupJoinRequest request) {
      if (request.getRequestId() == null || request.getRequestId().isBlank()) {
         request.setRequestId(UUID.randomUUID().toString());
      }
      try {
         this.firestore.collection(COLLECTION).document(request.getRequestId()).set(toMap(request)).get();
         return request;
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("save", e);
      }
   }

   @Override
   public Optional<GroupJoinRequest> findById(String requestId) {
      if (requestId == null || requestId.isBlank()) {
         return Optional.empty();
      }
      try {
         DocumentSnapshot doc = this.firestore.collection(COLLECTION).document(requestId).get().get();
         return doc.exists() && doc.getData() != null ? Optional.of(toEntity(doc.getData())) : Optional.empty();
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("findById", e);
      }
   }

   @Override
   public Optional<GroupJoinRequest> findPending(String gid, String applicantUid) {
      return this.listByGid(gid).stream()
         .filter(r -> applicantUid.equals(r.getApplicantUid()) && "PENDING".equals(r.getStatus()))
         .findFirst();
   }

   @Override
   public List<GroupJoinRequest> listByGid(String gid) {
      try {
         List<QueryDocumentSnapshot> docs = this.firestore.collection(COLLECTION).whereEqualTo("gid", gid).get().get().getDocuments();
         List<GroupJoinRequest> list = new ArrayList<>(docs.size());
         for (QueryDocumentSnapshot doc : docs) {
            list.add(toEntity(doc.getData()));
         }
         list.sort(Comparator.comparingLong(GroupJoinRequest::getCreatedAt).reversed());
         return list;
      } catch (ExecutionException | InterruptedException e) {
         throw this.error("listByGid", e);
      }
   }

   @Override
   public List<GroupJoinRequest> listPendingByGids(Collection<String> gids) {
      List<GroupJoinRequest> result = new ArrayList<>();
      if (gids == null || gids.isEmpty()) {
         return result;
      }
      for (String gid : gids) {
         for (GroupJoinRequest req : this.listByGid(gid)) {
            if ("PENDING".equals(req.getStatus())) {
               result.add(req);
            }
         }
      }
      result.sort(Comparator.comparingLong(GroupJoinRequest::getCreatedAt).reversed());
      return result;
   }

   @Override
   public GroupJoinRequest update(GroupJoinRequest request) {
      return this.save(request);
   }

   private static Map<String, Object> toMap(GroupJoinRequest r) {
      Map<String, Object> map = new HashMap<>();
      map.put("requestId", r.getRequestId());
      map.put("gid", r.getGid());
      map.put("applicantUid", r.getApplicantUid());
      map.put("inviterUid", r.getInviterUid());
      map.put("requestType", r.getRequestType());
      map.put("reason", r.getReason());
      map.put("status", r.getStatus());
      map.put("operatorUid", r.getOperatorUid());
      map.put("createdAt", r.getCreatedAt());
      map.put("handledAt", r.getHandledAt());
      return map;
   }

   private static GroupJoinRequest toEntity(Map<String, Object> data) {
      return GroupJoinRequest.builder()
         .requestId(FirestoreSupport.getString(data, "requestId"))
         .gid(FirestoreSupport.getString(data, "gid"))
         .applicantUid(FirestoreSupport.getString(data, "applicantUid"))
         .inviterUid(FirestoreSupport.getString(data, "inviterUid"))
         .requestType(FirestoreSupport.getString(data, "requestType"))
         .reason(FirestoreSupport.getString(data, "reason"))
         .status(FirestoreSupport.getString(data, "status"))
         .operatorUid(FirestoreSupport.getString(data, "operatorUid"))
         .createdAt(FirestoreSupport.getLong(data, "createdAt", 0L))
         .handledAt(FirestoreSupport.getLong(data, "handledAt", 0L))
         .build();
   }

   private BusinessException error(String op, Exception e) {
      if (e instanceof InterruptedException) {
         Thread.currentThread().interrupt();
      }
      return new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Firestore error during groupJoinRequest " + op, e);
   }
}
