package com.zzh.youchatbackend.common.storage;


public class RefreshTokenRecord {
   private String tokenHash;
   private String uid;
   private long expiresAt;
   private boolean revoked;
   private long createdAt;

   public static RefreshTokenRecord.RefreshTokenRecordBuilder builder() {
      return new RefreshTokenRecord.RefreshTokenRecordBuilder();
   }

   public String getTokenHash() {
      return this.tokenHash;
   }

   public String getUid() {
      return this.uid;
   }

   public long getExpiresAt() {
      return this.expiresAt;
   }

   public boolean isRevoked() {
      return this.revoked;
   }

   public long getCreatedAt() {
      return this.createdAt;
   }

   public void setTokenHash(final String tokenHash) {
      this.tokenHash = tokenHash;
   }

   public void setUid(final String uid) {
      this.uid = uid;
   }

   public void setExpiresAt(final long expiresAt) {
      this.expiresAt = expiresAt;
   }

   public void setRevoked(final boolean revoked) {
      this.revoked = revoked;
   }

   public void setCreatedAt(final long createdAt) {
      this.createdAt = createdAt;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof RefreshTokenRecord other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (this.getExpiresAt() != other.getExpiresAt()) {
         return false;
      } else if (this.isRevoked() != other.isRevoked()) {
         return false;
      } else if (this.getCreatedAt() != other.getCreatedAt()) {
         return false;
      } else {
         Object this$tokenHash = this.getTokenHash();
         Object other$tokenHash = other.getTokenHash();
         if (this$tokenHash == null ? other$tokenHash == null : this$tokenHash.equals(other$tokenHash)) {
            Object this$uid = this.getUid();
            Object other$uid = other.getUid();
            return this$uid == null ? other$uid == null : this$uid.equals(other$uid);
         } else {
            return false;
         }
      }
   }

   protected boolean canEqual(final Object other) {
      return other instanceof RefreshTokenRecord;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      long $expiresAt = this.getExpiresAt();
      result = result * 59 + (int)($expiresAt >>> 32 ^ $expiresAt);
      result = result * 59 + (this.isRevoked() ? 79 : 97);
      long $createdAt = this.getCreatedAt();
      result = result * 59 + (int)($createdAt >>> 32 ^ $createdAt);
      Object $tokenHash = this.getTokenHash();
      result = result * 59 + ($tokenHash == null ? 43 : $tokenHash.hashCode());
      Object $uid = this.getUid();
      return result * 59 + ($uid == null ? 43 : $uid.hashCode());
   }

   @Override
   public String toString() {
      return "RefreshTokenRecord(tokenHash="
         + this.getTokenHash()
         + ", uid="
         + this.getUid()
         + ", expiresAt="
         + this.getExpiresAt()
         + ", revoked="
         + this.isRevoked()
         + ", createdAt="
         + this.getCreatedAt()
         + ")";
   }

   public RefreshTokenRecord() {
   }

   public RefreshTokenRecord(final String tokenHash, final String uid, final long expiresAt, final boolean revoked, final long createdAt) {
      this.tokenHash = tokenHash;
      this.uid = uid;
      this.expiresAt = expiresAt;
      this.revoked = revoked;
      this.createdAt = createdAt;
   }

   public static class RefreshTokenRecordBuilder {
      private String tokenHash;
      private String uid;
      private long expiresAt;
      private boolean revoked;
      private long createdAt;

      RefreshTokenRecordBuilder() {
      }

      public RefreshTokenRecord.RefreshTokenRecordBuilder tokenHash(final String tokenHash) {
         this.tokenHash = tokenHash;
         return this;
      }

      public RefreshTokenRecord.RefreshTokenRecordBuilder uid(final String uid) {
         this.uid = uid;
         return this;
      }

      public RefreshTokenRecord.RefreshTokenRecordBuilder expiresAt(final long expiresAt) {
         this.expiresAt = expiresAt;
         return this;
      }

      public RefreshTokenRecord.RefreshTokenRecordBuilder revoked(final boolean revoked) {
         this.revoked = revoked;
         return this;
      }

      public RefreshTokenRecord.RefreshTokenRecordBuilder createdAt(final long createdAt) {
         this.createdAt = createdAt;
         return this;
      }

      public RefreshTokenRecord build() {
         return new RefreshTokenRecord(this.tokenHash, this.uid, this.expiresAt, this.revoked, this.createdAt);
      }

      @Override
      public String toString() {
         return "RefreshTokenRecord.RefreshTokenRecordBuilder(tokenHash="
            + this.tokenHash
            + ", uid="
            + this.uid
            + ", expiresAt="
            + this.expiresAt
            + ", revoked="
            + this.revoked
            + ", createdAt="
            + this.createdAt
            + ")";
      }
   }
}
