package com.zzh.youchatbackend.common.entity.vo;


public class ResponseVO<T> {
   private int code;
   private String msg;
   private T data;
   public Long timestamp = System.currentTimeMillis();

   public static <T> ResponseVO<T> success(T data) {
      ResponseVO<T> response = new ResponseVO<>();
      response.setCode(200);
      response.setMsg("success");
      response.setData(data);
      return response;
   }

   public static <T> ResponseVO<T> fail(int code, String msg) {
      ResponseVO<T> response = new ResponseVO<>();
      response.setCode(code);
      response.setMsg(msg);
      return response;
   }

   public int getCode() {
      return this.code;
   }

   public String getMsg() {
      return this.msg;
   }

   public T getData() {
      return this.data;
   }

   public Long getTimestamp() {
      return this.timestamp;
   }

   public void setCode(final int code) {
      this.code = code;
   }

   public void setMsg(final String msg) {
      this.msg = msg;
   }

   public void setData(final T data) {
      this.data = data;
   }

   public void setTimestamp(final Long timestamp) {
      this.timestamp = timestamp;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof ResponseVO<?> other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (this.getCode() != other.getCode()) {
         return false;
      } else {
         Object this$timestamp = this.getTimestamp();
         Object other$timestamp = other.getTimestamp();
         if (this$timestamp == null ? other$timestamp == null : this$timestamp.equals(other$timestamp)) {
            Object this$msg = this.getMsg();
            Object other$msg = other.getMsg();
            if (this$msg == null ? other$msg == null : this$msg.equals(other$msg)) {
               Object this$data = this.getData();
               Object other$data = other.getData();
               return this$data == null ? other$data == null : this$data.equals(other$data);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   protected boolean canEqual(final Object other) {
      return other instanceof ResponseVO;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getCode();
      Object $timestamp = this.getTimestamp();
      result = result * 59 + ($timestamp == null ? 43 : $timestamp.hashCode());
      Object $msg = this.getMsg();
      result = result * 59 + ($msg == null ? 43 : $msg.hashCode());
      Object $data = this.getData();
      return result * 59 + ($data == null ? 43 : $data.hashCode());
   }

   @Override
   public String toString() {
      return "ResponseVO(code=" + this.getCode() + ", msg=" + this.getMsg() + ", data=" + this.getData() + ", timestamp=" + this.getTimestamp() + ")";
   }
}
