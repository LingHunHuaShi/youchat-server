package com.zzh.youchatbackend.common.exception;

import org.springframework.http.HttpStatus;

public class BusinessException extends RuntimeException {
   private final HttpStatus status;

   public BusinessException(String message) {
      this(HttpStatus.BAD_REQUEST, message);
   }

   public BusinessException(HttpStatus status, String message) {
      super(message);
      this.status = status;
   }

   public BusinessException(String message, Throwable cause) {
      this(HttpStatus.INTERNAL_SERVER_ERROR, message, cause);
   }

   public BusinessException(HttpStatus status, String message, Throwable cause) {
      super(message, cause);
      this.status = status;
   }

   public HttpStatus getStatus() {
      return this.status;
   }
}
