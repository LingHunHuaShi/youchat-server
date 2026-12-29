package com.zzh.youchatbackend.module.chat.service;

import com.zzh.youchatbackend.common.entity.enums.PrivacyLevelEnum;
import com.zzh.youchatbackend.common.entity.po.User;
import com.zzh.youchatbackend.common.exception.BusinessException;
import com.zzh.youchatbackend.common.storage.ContactApplyRepository;
import com.zzh.youchatbackend.common.storage.ContactRepository;
import com.zzh.youchatbackend.common.storage.ConversationRepository;
import com.zzh.youchatbackend.common.storage.UserRepository;
import com.zzh.youchatbackend.module.chat.entity.enums.ContactApplyStatusEnum;
import com.zzh.youchatbackend.module.chat.entity.enums.ContactStatusEnum;
import com.zzh.youchatbackend.module.chat.entity.enums.UserContactEnum;
import com.zzh.youchatbackend.module.chat.entity.po.Contact;
import com.zzh.youchatbackend.module.chat.entity.po.ContactApply;
import com.zzh.youchatbackend.module.chat.entity.po.Conversation;
import com.zzh.youchatbackend.module.chat.entity.vo.ContactApplyVO;
import com.zzh.youchatbackend.module.chat.entity.vo.ContactVO;
import com.zzh.youchatbackend.module.chat.entity.vo.UpdateContactRequest;
import com.zzh.youchatbackend.module.common.entity.vo.UserVO;
import com.zzh.youchatbackend.module.push.service.PushService;
import com.zzh.youchatbackend.module.ws.WebSocketSessionRegistry;
import com.zzh.youchatbackend.module.ws.WsFrame;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class ContactService {
   private final ContactRepository contactRepository;
   private final ContactApplyRepository contactApplyRepository;
   private final ConversationRepository conversationRepository;
   private final UserRepository userRepository;
   private final WebSocketSessionRegistry sessionRegistry;
   private final PushService pushService;

   public ContactService(
      ContactRepository contactRepository,
      ContactApplyRepository contactApplyRepository,
      ConversationRepository conversationRepository,
      UserRepository userRepository,
      WebSocketSessionRegistry sessionRegistry,
      PushService pushService
   ) {
      this.contactRepository = contactRepository;
      this.contactApplyRepository = contactApplyRepository;
      this.conversationRepository = conversationRepository;
      this.userRepository = userRepository;
      this.sessionRegistry = sessionRegistry;
      this.pushService = pushService;
   }

   public List<ContactVO> listFriends(String uid) {
      List<Contact> contacts = this.contactRepository.listByUid(uid);
      List<ContactVO> result = new ArrayList<>();
      for (Contact c : contacts) {
         if (c.getContactType() == UserContactEnum.USER && c.getStatus() == ContactStatusEnum.NORMAL) {
            result.add(this.toContactVO(uid, c));
         }
      }
      result.sort(Comparator.comparing(vo -> {
         String g = vo.getGroupName() == null ? "" : vo.getGroupName();
         String name = vo.getRemark() != null && !vo.getRemark().isBlank()
            ? vo.getRemark()
            : (vo.getUser() != null && vo.getUser().getNickName() != null ? vo.getUser().getNickName() : vo.getContactId());
         return g.toLowerCase(Locale.ROOT) + "|" + name.toLowerCase(Locale.ROOT);
      }));
      return result;
   }

   public List<ContactVO> listBlacklist(String uid) {
      return this.contactRepository.listByUid(uid).stream()
         .filter(c -> c.getContactType() == UserContactEnum.USER && c.getStatus() == ContactStatusEnum.BLACKLISTED)
         .map(c -> this.toContactVO(uid, c))
         .toList();
   }

   public List<String> listFriendGroups(String uid) {
      Set<String> groups = new LinkedHashSet<>();
      for (Contact c : this.contactRepository.listByUid(uid)) {
         if (c.getContactType() == UserContactEnum.USER && c.getStatus() == ContactStatusEnum.NORMAL) {
            String gn = c.getGroupName();
            if (gn != null && !gn.isBlank()) {
               groups.add(gn.trim());
            }
         }
      }
      return new ArrayList<>(groups);
   }

   public ContactVO updateContact(String uid, String contactUid, UpdateContactRequest req) {
      Contact contact = this.contactRepository.find(uid, contactUid)
         .filter(c -> c.getContactType() == UserContactEnum.USER && c.getStatus() == ContactStatusEnum.NORMAL)
         .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Friend not found"));
      if (req.getRemark() != null) {
         contact.setRemark(req.getRemark().trim());
      }
      if (req.getGroupName() != null) {
         contact.setGroupName(req.getGroupName().trim());
      }
      contact.setUpdateTime(LocalDateTime.now());
      this.contactRepository.upsert(contact);
      return this.toContactVO(uid, contact);
   }

   public void blockUser(String uid, String targetUid) {
      if (uid.equals(targetUid)) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Cannot block yourself");
      }
      this.userRepository.findByUid(targetUid).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "User not found"));
      LocalDateTime now = LocalDateTime.now();
      Contact mine = this.contactRepository.find(uid, targetUid).orElse(
         Contact.builder().uid(uid).contactId(targetUid).contactType(UserContactEnum.USER).createTime(now).build()
      );
      mine.setStatus(ContactStatusEnum.BLACKLISTED);
      mine.setUpdateTime(now);
      this.contactRepository.upsert(mine);

      this.contactRepository.find(targetUid, uid).ifPresent(peer -> {
         if (peer.getStatus() == ContactStatusEnum.NORMAL) {
            peer.setStatus(ContactStatusEnum.BE_BLACKLISTED);
            peer.setUpdateTime(now);
            this.contactRepository.upsert(peer);
         }
      });
   }

   public void unblockUser(String uid, String targetUid) {
      Optional<Contact> mineOpt = this.contactRepository.find(uid, targetUid);
      if (mineOpt.isEmpty() || mineOpt.get().getStatus() != ContactStatusEnum.BLACKLISTED) {
         return;
      }
      LocalDateTime now = LocalDateTime.now();
      Optional<Contact> peerOpt = this.contactRepository.find(targetUid, uid);
      if (peerOpt.isPresent() && peerOpt.get().getStatus() == ContactStatusEnum.BE_BLACKLISTED) {
         Contact mine = mineOpt.get();
         mine.setStatus(ContactStatusEnum.NORMAL);
         mine.setUpdateTime(now);
         this.contactRepository.upsert(mine);

         Contact peer = peerOpt.get();
         peer.setStatus(ContactStatusEnum.NORMAL);
         peer.setUpdateTime(now);
         this.contactRepository.upsert(peer);
      } else {
         this.contactRepository.delete(uid, targetUid);
      }
   }

   public ContactApplyVO applyFriend(String applicantUid, String targetUid, String applyInfo) {
      if (applicantUid.equals(targetUid)) {
         throw new BusinessException(HttpStatus.BAD_REQUEST, "Cannot add yourself as a friend");
      }
      User target = this.userRepository.findByUid(targetUid).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Target user not found"));
      User applicant = this.userRepository.findByUid(applicantUid).orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Applicant not found"));
      Optional<Contact> existingContact = this.contactRepository.find(applicantUid, targetUid);
      if (existingContact.isPresent() && existingContact.get().getStatus() == ContactStatusEnum.NORMAL) {
         throw new BusinessException(HttpStatus.CONFLICT, "Already friends");
      }
      Optional<Contact> targetContact = this.contactRepository.find(targetUid, applicantUid);
      if (targetContact.isPresent() && targetContact.get().getStatus() == ContactStatusEnum.BLACKLISTED) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "Cannot send friend request to this user");
      }
      PrivacyLevelEnum privacy = target.getPrivacyLevel() == null ? PrivacyLevelEnum.LEVEL_1 : target.getPrivacyLevel();
      if (privacy == PrivacyLevelEnum.LEVEL_2) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "This user does not accept friend requests");
      }
      LocalDateTime now = LocalDateTime.now();
      if (privacy == PrivacyLevelEnum.LEVEL_0) {
         ContactApply auto = ContactApply.builder()
            .applicantId(applicantUid)
            .contactId(targetUid)
            .contactType(UserContactEnum.USER)
            .applyTime(now)
            .status(ContactApplyStatusEnum.ACCEPTED)
            .operatorId(targetUid)
            .applyInfo(applyInfo == null ? "" : applyInfo.trim())
            .build();
         this.contactApplyRepository.save(auto);
         this.createMutualFriendship(applicantUid, targetUid, now);
         ContactApplyVO vo = this.toApplyVO(auto, target);
         this.pushFriendAccepted(applicantUid, targetUid);
         this.pushService.notifyFriendAccepted(targetUid, applicantUid, Conversation.directConversationId(applicantUid, targetUid));
         return vo;
      }
      Optional<ContactApply> pending = this.contactApplyRepository.findPending(applicantUid, targetUid);
      if (pending.isPresent()) {
         return this.toApplyVO(pending.get(), target);
      }
      ContactApply apply = ContactApply.builder()
         .applicantId(applicantUid)
         .contactId(targetUid)
         .contactType(UserContactEnum.USER)
         .applyTime(now)
         .status(ContactApplyStatusEnum.NOT_OPERATED)
         .applyInfo(applyInfo == null ? "" : applyInfo.trim())
         .build();
      this.contactApplyRepository.save(apply);
      ContactApplyVO incomingPayload = this.toApplyVO(apply, applicant);
      this.sessionRegistry.sendToUser(targetUid, WsFrame.builder().type("FRIEND_REQUEST").payload(incomingPayload).build());
      this.pushService.notifyFriendRequest(applicantUid, targetUid, apply.getApplyInfo());
      return this.toApplyVO(apply, target);
   }

   public Map<String, List<ContactApplyVO>> listApplies(String uid) {
      List<ContactApplyVO> incoming = this.contactApplyRepository.listIncoming(uid).stream()
         .map(a -> this.toApplyVO(a, this.userRepository.findByUid(a.getApplicantId()).orElse(null)))
         .toList();
      List<ContactApplyVO> outgoing = this.contactApplyRepository.listOutgoing(uid).stream()
         .map(a -> this.toApplyVO(a, this.userRepository.findByUid(a.getContactId()).orElse(null)))
         .toList();
      return Map.of("incoming", incoming, "outgoing", outgoing);
   }

   public ContactApplyVO handleApply(String operatorUid, long applyId, String actionRaw) {
      ContactApply apply = this.contactApplyRepository.findById(applyId)
         .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Friend request not found"));
      if (!operatorUid.equals(apply.getContactId())) {
         throw new BusinessException(HttpStatus.FORBIDDEN, "Not allowed to handle this friend request");
      }
      if (apply.getStatus() != ContactApplyStatusEnum.NOT_OPERATED) {
         throw new BusinessException(HttpStatus.CONFLICT, "Friend request already processed");
      }
      String action = actionRaw.trim().toUpperCase(Locale.ROOT);
      ContactApplyStatusEnum newStatus;
      switch (action) {
         case "ACCEPT" -> {
            newStatus = ContactApplyStatusEnum.ACCEPTED;
            this.createMutualFriendship(apply.getApplicantId(), apply.getContactId(), LocalDateTime.now());
            this.pushFriendAccepted(apply.getApplicantId(), apply.getContactId());
            this.pushService.notifyFriendAccepted(
               apply.getApplicantId(), operatorUid, Conversation.directConversationId(apply.getApplicantId(), operatorUid)
            );
         }
         case "REJECT" -> newStatus = ContactApplyStatusEnum.REJECTED;
         case "BLOCK" -> {
            newStatus = ContactApplyStatusEnum.REJECTED_AND_BLACKLISTED;
            LocalDateTime now = LocalDateTime.now();
            this.contactRepository.upsert(Contact.builder()
               .uid(operatorUid).contactId(apply.getApplicantId()).contactType(UserContactEnum.USER)
               .status(ContactStatusEnum.BLACKLISTED).createTime(now).updateTime(now).build());
         }
         default -> throw new BusinessException(HttpStatus.BAD_REQUEST, "Invalid action: " + actionRaw);
      }
      ContactApply updated = this.contactApplyRepository.updateStatus(applyId, newStatus, operatorUid);
      User applicant = this.userRepository.findByUid(apply.getApplicantId()).orElse(null);
      return this.toApplyVO(updated, applicant);
   }

   public void deleteFriend(String uid, String contactUid) {
      LocalDateTime now = LocalDateTime.now();
      this.contactRepository.find(uid, contactUid).ifPresent(c -> {
         c.setStatus(ContactStatusEnum.DELETED);
         c.setUpdateTime(now);
         this.contactRepository.upsert(c);
      });
      this.contactRepository.find(contactUid, uid).ifPresent(c -> {
         c.setStatus(ContactStatusEnum.BE_DELETED);
         c.setUpdateTime(now);
         this.contactRepository.upsert(c);
      });
   }

   private void createMutualFriendship(String uidA, String uidB, LocalDateTime now) {
      this.contactRepository.upsert(Contact.builder()
         .uid(uidA).contactId(uidB).contactType(UserContactEnum.USER)
         .status(ContactStatusEnum.NORMAL).createTime(now).updateTime(now).build());
      this.contactRepository.upsert(Contact.builder()
         .uid(uidB).contactId(uidA).contactType(UserContactEnum.USER)
         .status(ContactStatusEnum.NORMAL).createTime(now).updateTime(now).build());
      this.conversationRepository.getOrCreateDirect(uidA, uidB);
   }

   private void pushFriendAccepted(String uidA, String uidB) {
      String cid = Conversation.directConversationId(uidA, uidB);
      User userA = this.userRepository.findByUid(uidA).orElse(null);
      User userB = this.userRepository.findByUid(uidB).orElse(null);
      this.sessionRegistry.sendToUser(uidA, WsFrame.builder().type("FRIEND_ACCEPTED").payload(
         Map.<String, Object>of("conversationId", cid, "peerUid", uidB, "peer", userB == null ? Map.of() : UserVO.of(userB, this.sessionRegistry.isOnline(uidB)))
      ).build());
      this.sessionRegistry.sendToUser(uidB, WsFrame.builder().type("FRIEND_ACCEPTED").payload(
         Map.<String, Object>of("conversationId", cid, "peerUid", uidA, "peer", userA == null ? Map.of() : UserVO.of(userA, this.sessionRegistry.isOnline(uidA)))
      ).build());
   }

   private ContactVO toContactVO(String uid, Contact c) {
      UserVO peerVo = this.userRepository.findByUid(c.getContactId()).map(u -> UserVO.of(u, this.sessionRegistry.isOnline(u.getUid()))).orElse(null);
      return ContactVO.builder()
         .uid(c.getUid())
         .contactId(c.getContactId())
         .status(c.getStatus().name())
         .conversationId(Conversation.directConversationId(uid, c.getContactId()))
         .user(peerVo)
         .remark(c.getRemark())
         .groupName(c.getGroupName())
         .build();
   }

   private ContactApplyVO toApplyVO(ContactApply a, User peer) {
      return ContactApplyVO.builder()
         .applyId(a.getApplyId())
         .applicantId(a.getApplicantId())
         .contactId(a.getContactId())
         .status(a.getStatus())
         .applyInfo(a.getApplyInfo())
         .applyTime(a.getApplyTime())
         .peer(peer == null ? null : UserVO.of(peer, this.sessionRegistry.isOnline(peer.getUid())))
         .build();
   }
}
