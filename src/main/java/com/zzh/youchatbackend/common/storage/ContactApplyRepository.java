package com.zzh.youchatbackend.common.storage;

import com.zzh.youchatbackend.module.chat.entity.enums.ContactApplyStatusEnum;
import com.zzh.youchatbackend.module.chat.entity.po.ContactApply;
import java.util.List;
import java.util.Optional;

public interface ContactApplyRepository {
   ContactApply save(ContactApply apply);

   Optional<ContactApply> findById(long applyId);

   Optional<ContactApply> findPending(String applicantId, String contactId);

   List<ContactApply> listIncoming(String contactId);

   List<ContactApply> listOutgoing(String applicantId);

   ContactApply updateStatus(long applyId, ContactApplyStatusEnum status, String operatorId);
}
