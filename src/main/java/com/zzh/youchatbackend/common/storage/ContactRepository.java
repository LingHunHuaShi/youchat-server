package com.zzh.youchatbackend.common.storage;

import com.zzh.youchatbackend.module.chat.entity.po.Contact;
import java.util.List;
import java.util.Optional;

public interface ContactRepository {
   Optional<Contact> find(String uid, String contactId);

   List<Contact> listByUid(String uid);

   Contact upsert(Contact contact);

   void delete(String uid, String contactId);
}
