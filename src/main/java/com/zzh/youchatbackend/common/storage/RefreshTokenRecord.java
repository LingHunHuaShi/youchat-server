package com.zzh.youchatbackend.common.storage;


public class RefreshTokenRecord {
   private String tokenHash;
   private String uid;
   private long expiresAt;
   private boolean revoked;
   private long createdAt;
   private long rotatedAt;
   private String deviceId;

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

   public long getRotatedAt() {
      return this.rotatedAt;
   }

   public String getDeviceId() {
      return this.deviceId;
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

   public void setRotatedAt(final long rotatedAt) {
      this.rotatedAt = rotatedAt;
   }

   public void setDeviceId(final String deviceId) {
      this.deviceId = deviceId;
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
      } else if (this.getRotatedAt() != other.getRotatedAt()) {
         return false;
      } else {
         Object this$tokenHash = this.getTokenHash();
         Object other$tokenHash = other.getTokenHash();
         if (this$tokenHash == null ? other$tokenHash == null : this$tokenHash.equals(other$tokenHash)) {
            Object this$uid = this.getUid();
            Object other$uid = other.getUid();
            if (this$uid == null ? other$uid == null : this$uid.equals(other$uid)) {
               Object this$deviceId = this.getDeviceId();
               Object other$deviceId = other.getDeviceId();
               return this$deviceId == null ? other$deviceId == null : this$deviceId.equals(other$deviceId);
            } else {
               return false;
            }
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
      long $rotatedAt = this.getRotatedAt();
      result = result * 59 + (int)($rotatedAt >>> 32 ^ $rotatedAt);
      Object $tokenHash = this.getTokenHash();
      result = result * 59 + ($tokenHash == null ? 43 : $tokenHash.hashCode());
      Object $uid = this.getUid();
      result = result * 59 + ($uid == null ? 43 : $uid.hashCode());
      Object $deviceId = this.getDeviceId();
      return result * 59 + ($deviceId == null ? 43 : $deviceId.hashCode());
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
         + ", rotatedAt="
         + this.getRotatedAt()
         + ", deviceId="
         + this.getDeviceId()
         + ")";
   }

   public RefreshTokenRecord() {
   }

   public RefreshTokenRecord(final String tokenHash, final String uid, final long expiresAt, final boolean revoked, final long createdAt) {
      this(tokenHash, uid, expiresAt, revoked, createdAt, 0L, null);
   }

   public RefreshTokenRecord(
      final String tokenHash,
      final String uid,
      final long expiresAt,
      final boolean revoked,
      final long createdAt,
      final long rotatedAt,
      final String deviceId
   ) {
      this.tokenHash = tokenHash;
      this.uid = uid;
      this.expiresAt = expiresAt;
      this.revoked = revoked;
      this.createdAt = createdAt;
      this.rotatedAt = rotatedAt;
      this.deviceId = deviceId;
   }

   public static class RefreshTokenRecordBuilder {
      private String tokenHash;
      private String uid;
      private long expiresAt;
      private boolean revoked;
      private long createdAt;
      private long rotatedAt;
      private String deviceId;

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

      public RefreshTokenRecord.RefreshTokenRecordBuilder rotatedAt(final long rotatedAt) {
         this.rotatedAt = rotatedAt;
         return this;
      }

      public RefreshTokenRecord.RefreshTokenRecordBuilder deviceId(final String deviceId) {
         this.deviceId = deviceId;
         return this;
      }

      public RefreshTokenRecord build() {
         return new RefreshTokenRecord(this.tokenHash, this.uid, this.expiresAt, this.revoked, this.createdAt, this.rotatedAt, this.deviceId);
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
            + ", rotatedAt="
            + this.rotatedAt
            + ", deviceId="
            + this.deviceId
            + ")";
      }
   }
}
