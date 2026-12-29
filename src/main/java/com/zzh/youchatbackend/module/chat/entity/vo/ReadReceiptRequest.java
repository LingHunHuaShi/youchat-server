package com.zzh.youchatbackend.module.chat.entity.vo;

import jakarta.validation.constraints.Min;

public class ReadReceiptRequest {
   @Min(
      value = 0L,
      message = "readSeq must be >= 0"
   )
   private long readSeq;

   public long getReadSeq() {
      return this.readSeq;
   }

   public void setReadSeq(final long readSeq) {
      this.readSeq = readSeq;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof ReadReceiptRequest other)) {
         return false;
      } else {
         return !other.canEqual(this) ? false : this.getReadSeq() == other.getReadSeq();
      }
   }

   protected boolean canEqual(final Object other) {
      return other instanceof ReadReceiptRequest;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      long $readSeq = this.getReadSeq();
      return result * 59 + (int)($readSeq >>> 32 ^ $readSeq);
   }

   @Override
   public String toString() {
      return "ReadReceiptRequest(readSeq=" + this.getReadSeq() + ")";
   }

   public ReadReceiptRequest() {
   }

   public ReadReceiptRequest(final long readSeq) {
      this.readSeq = readSeq;
   }
}
