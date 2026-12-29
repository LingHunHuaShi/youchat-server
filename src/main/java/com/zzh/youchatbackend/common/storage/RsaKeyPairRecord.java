package com.zzh.youchatbackend.common.storage;


public class RsaKeyPairRecord {
   private String publicKeyPem;
   private String privateKeyPem;
   private long updatedAt;

   public static RsaKeyPairRecord.RsaKeyPairRecordBuilder builder() {
      return new RsaKeyPairRecord.RsaKeyPairRecordBuilder();
   }

   public String getPublicKeyPem() {
      return this.publicKeyPem;
   }

   public String getPrivateKeyPem() {
      return this.privateKeyPem;
   }

   public long getUpdatedAt() {
      return this.updatedAt;
   }

   public void setPublicKeyPem(final String publicKeyPem) {
      this.publicKeyPem = publicKeyPem;
   }

   public void setPrivateKeyPem(final String privateKeyPem) {
      this.privateKeyPem = privateKeyPem;
   }

   public void setUpdatedAt(final long updatedAt) {
      this.updatedAt = updatedAt;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof RsaKeyPairRecord other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (this.getUpdatedAt() != other.getUpdatedAt()) {
         return false;
      } else {
         Object this$publicKeyPem = this.getPublicKeyPem();
         Object other$publicKeyPem = other.getPublicKeyPem();
         if (this$publicKeyPem == null ? other$publicKeyPem == null : this$publicKeyPem.equals(other$publicKeyPem)) {
            Object this$privateKeyPem = this.getPrivateKeyPem();
            Object other$privateKeyPem = other.getPrivateKeyPem();
            return this$privateKeyPem == null ? other$privateKeyPem == null : this$privateKeyPem.equals(other$privateKeyPem);
         } else {
            return false;
         }
      }
   }

   protected boolean canEqual(final Object other) {
      return other instanceof RsaKeyPairRecord;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      long $updatedAt = this.getUpdatedAt();
      result = result * 59 + (int)($updatedAt >>> 32 ^ $updatedAt);
      Object $publicKeyPem = this.getPublicKeyPem();
      result = result * 59 + ($publicKeyPem == null ? 43 : $publicKeyPem.hashCode());
      Object $privateKeyPem = this.getPrivateKeyPem();
      return result * 59 + ($privateKeyPem == null ? 43 : $privateKeyPem.hashCode());
   }

   @Override
   public String toString() {
      return "RsaKeyPairRecord(publicKeyPem="
         + this.getPublicKeyPem()
         + ", privateKeyPem="
         + this.getPrivateKeyPem()
         + ", updatedAt="
         + this.getUpdatedAt()
         + ")";
   }

   public RsaKeyPairRecord() {
   }

   public RsaKeyPairRecord(final String publicKeyPem, final String privateKeyPem, final long updatedAt) {
      this.publicKeyPem = publicKeyPem;
      this.privateKeyPem = privateKeyPem;
      this.updatedAt = updatedAt;
   }

   public static class RsaKeyPairRecordBuilder {
      private String publicKeyPem;
      private String privateKeyPem;
      private long updatedAt;

      RsaKeyPairRecordBuilder() {
      }

      public RsaKeyPairRecord.RsaKeyPairRecordBuilder publicKeyPem(final String publicKeyPem) {
         this.publicKeyPem = publicKeyPem;
         return this;
      }

      public RsaKeyPairRecord.RsaKeyPairRecordBuilder privateKeyPem(final String privateKeyPem) {
         this.privateKeyPem = privateKeyPem;
         return this;
      }

      public RsaKeyPairRecord.RsaKeyPairRecordBuilder updatedAt(final long updatedAt) {
         this.updatedAt = updatedAt;
         return this;
      }

      public RsaKeyPairRecord build() {
         return new RsaKeyPairRecord(this.publicKeyPem, this.privateKeyPem, this.updatedAt);
      }

      @Override
      public String toString() {
         return "RsaKeyPairRecord.RsaKeyPairRecordBuilder(publicKeyPem="
            + this.publicKeyPem
            + ", privateKeyPem="
            + this.privateKeyPem
            + ", updatedAt="
            + this.updatedAt
            + ")";
      }
   }
}
