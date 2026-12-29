package com.zzh.youchatbackend.common.storage.firestore;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.zzh.youchatbackend.common.entity.enums.GenderEnum;
import com.zzh.youchatbackend.common.entity.enums.PrivacyLevelEnum;
import com.zzh.youchatbackend.common.entity.enums.UserStatusEnum;
import com.zzh.youchatbackend.common.entity.po.User;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.UserRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = {"youchat.storage.type"}, havingValue = "firestore", matchIfMissing = true)
public class FirestoreUserRepository implements UserRepository {
   static final String COLLECTION = "users";
   private final Firestore firestore;

   public FirestoreUserRepository(Firestore firestore) {
      this.firestore = firestore;
   }

   @Override
   public Optional<User> findByUid(String uid) {
      if (uid != null && !uid.isBlank()) {
         try {
            DocumentSnapshot doc = this.firestore.collection(COLLECTION).document(uid).get().get();
            return doc.exists() && doc.getData() != null ? Optional.of(this.toUser(doc.getData())) : Optional.empty();
         } catch (ExecutionException | InterruptedException var3) {
            throw this.firestoreError("findByUid", var3);
         }
      } else {
         return Optional.empty();
      }
   }

   @Override
   public Optional<User> findByEmail(String email) {
      if (email != null && !email.isBlank()) {
         String normalized = email.trim().toLowerCase(Locale.ROOT);
         try {
            List<QueryDocumentSnapshot> docs = this.firestore.collection(COLLECTION).whereEqualTo("emailLower", normalized).limit(1).get().get().getDocuments();
            return docs.isEmpty() ? Optional.empty() : Optional.of(this.toUser(docs.get(0).getData()));
         } catch (ExecutionException | InterruptedException var4) {
            throw this.firestoreError("findByEmail", var4);
         }
      } else {
         return Optional.empty();
      }
   }

   @Override
   public User save(User user) {
      try {
         this.firestore.collection(COLLECTION).document(user.getUid()).set(this.toMap(user)).get();
         return user;
      } catch (ExecutionException | InterruptedException var3) {
         throw this.firestoreError("save", var3);
      }
   }

   @Override
   public User update(User user) {
      return this.save(user);
   }

   @Override
   public List<User> search(String keyword, int limit) {
      if (keyword != null && !keyword.isBlank()) {
         String trimmed = keyword.trim();
         String lower = trimmed.toLowerCase(Locale.ROOT);
         List<User> matches = new ArrayList<>();
         Set<String> seen = new HashSet<>();
         this.findByUid(trimmed).ifPresent(ux -> {
            if (seen.add(ux.getUid())) {
               matches.add(ux);
            }
         });
         if (matches.size() < limit) {
            this.findByEmail(lower).ifPresent(ux -> {
               if (seen.add(ux.getUid())) {
                  matches.add(ux);
               }
            });
         }
         if (matches.size() < limit) {
            try {
               for (QueryDocumentSnapshot doc : this.firestore.collection(COLLECTION).limit(200).get().get().getDocuments()) {
                  if (matches.size() >= limit) {
                     break;
                  }
                  User u = this.toUser(doc.getData());
                  if (!seen.contains(u.getUid())) {
                     boolean matchUid = u.getUid() != null && u.getUid().toLowerCase(Locale.ROOT).contains(lower);
                     boolean matchEmail = u.getEmail() != null && u.getEmail().toLowerCase(Locale.ROOT).contains(lower);
                     boolean matchNick = u.getNickName() != null && u.getNickName().toLowerCase(Locale.ROOT).contains(lower);
                     if (matchUid || matchEmail || matchNick) {
                        seen.add(u.getUid());
                        matches.add(u);
                     }
                  }
               }
            } catch (ExecutionException | InterruptedException var14) {
               throw this.firestoreError("search", var14);
            }
         }
         return matches;
      } else {
         return List.of();
      }
   }

   @Override
   public List<User> findAll() {
      try {
         List<QueryDocumentSnapshot> docs = this.firestore.collection(COLLECTION).get().get().getDocuments();
         List<User> list = new ArrayList<>(docs.size());
         for (QueryDocumentSnapshot doc : docs) {
            list.add(this.toUser(doc.getData()));
         }
         return list;
      } catch (ExecutionException | InterruptedException var5) {
         throw this.firestoreError("findAll", var5);
      }
   }

   private Map<String, Object> toMap(User user) {
      Map<String, Object> map = new HashMap<>();
      map.put("uid", user.getUid());
      map.put("email", user.getEmail());
      map.put("emailLower", user.getEmail() == null ? null : user.getEmail().trim().toLowerCase(Locale.ROOT));
      map.put("nickName", user.getNickName());
      map.put("privacyLevel", (user.getPrivacyLevel() == null ? PrivacyLevelEnum.LEVEL_1 : user.getPrivacyLevel()).name());
      map.put("gender", (user.getGender() == null ? GenderEnum.UNKNOWN : user.getGender()).name());
      map.put("password", user.getPassword());
      map.put("introduction", user.getIntroduction());
      map.put("status", (user.getStatus() == null ? UserStatusEnum.OFFLINE : user.getStatus()).name());
      map.put("createTime", FirestoreSupport.toEpochMillis(user.getCreateTime()));
      map.put("lastLoginTime", FirestoreSupport.toEpochMillis(user.getLastLoginTime()));
      map.put("lastLogoutTime", user.getLastLogoutTime());
      map.put("areaName", user.getAreaName());
      map.put("areaCode", user.getAreaCode());
      map.put("avatarUrl", user.getAvatarUrl());
      map.put("avatarMediaId", user.getAvatarMediaId());
      return map;
   }

   private User toUser(Map<String, Object> data) {
      String privacy = FirestoreSupport.getString(data, "privacyLevel");
      String gender = FirestoreSupport.getString(data, "gender");
      String status = FirestoreSupport.getString(data, "status");
      Object lastLogout = data.get("lastLogoutTime");
      return User.builder()
         .uid(FirestoreSupport.getString(data, "uid"))
         .email(FirestoreSupport.getString(data, "email"))
         .nickName(FirestoreSupport.getString(data, "nickName"))
         .privacyLevel(privacy == null ? PrivacyLevelEnum.LEVEL_1 : PrivacyLevelEnum.valueOf(privacy))
         .gender(gender == null ? GenderEnum.UNKNOWN : GenderEnum.valueOf(gender))
         .password(FirestoreSupport.getString(data, "password"))
         .introduction(FirestoreSupport.getString(data, "introduction"))
         .status(status == null ? UserStatusEnum.OFFLINE : UserStatusEnum.valueOf(status))
         .createTime(FirestoreSupport.fromEpochMillis(data.get("createTime")))
         .lastLoginTime(FirestoreSupport.fromEpochMillis(data.get("lastLoginTime")))
         .lastLogoutTime(lastLogout instanceof Number n ? n.longValue() : null)
         .areaName(FirestoreSupport.getString(data, "areaName"))
         .areaCode(FirestoreSupport.getString(data, "areaCode"))
         .avatarUrl(FirestoreSupport.getString(data, "avatarUrl"))
         .avatarMediaId(FirestoreSupport.getString(data, "avatarMediaId"))
         .build();
   }

   private BusinessException firestoreError(String op, Exception e) {
      if (e instanceof InterruptedException) {
         Thread.currentThread().interrupt();
      }
      return new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "Firestore error during " + op, e);
   }
}
