package com.zzh.youchatbackend.common.exception;

import com.zzh.youchatbackend.common.entity.vo.ResponseVO;
import jakarta.validation.ConstraintViolationException;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
   private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

   @ExceptionHandler({MethodArgumentNotValidException.class})
   public ResponseEntity<ResponseVO<Void>> handleValidation(MethodArgumentNotValidException e) {
      String msg = e.getBindingResult().getFieldErrors().stream().map(DefaultMessageSourceResolvable::getDefaultMessage).collect(Collectors.joining("; "));
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseVO.fail(HttpStatus.BAD_REQUEST.value(), msg.isBlank() ? "Invalid request" : msg));
   }

   @ExceptionHandler({ConstraintViolationException.class})
   public ResponseEntity<ResponseVO<Void>> handleConstraintViolation(ConstraintViolationException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseVO.fail(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
   }

   @ExceptionHandler({HttpMessageNotReadableException.class})
   public ResponseEntity<ResponseVO<Void>> handleHttpMessageNotReadable(HttpMessageNotReadableException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseVO.fail(HttpStatus.BAD_REQUEST.value(), "Malformed JSON request"));
   }

   @ExceptionHandler({MissingRequestHeaderException.class, MissingServletRequestParameterException.class})
   public ResponseEntity<ResponseVO<Void>> handleMissingParam(Exception e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseVO.fail(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
   }

   @ExceptionHandler({NoResourceFoundException.class})
   public ResponseEntity<ResponseVO<Void>> handleNoResourceFound(NoResourceFoundException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ResponseVO.fail(HttpStatus.NOT_FOUND.value(), "Resource not found"));
   }

   @ExceptionHandler({BadRequestException.class})
   public ResponseEntity<ResponseVO<Void>> handleBadRequest(BadRequestException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseVO.fail(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
   }

   @ExceptionHandler({RedisException.class})
   public ResponseEntity<ResponseVO<Void>> handleRedisException(RedisException e) {
      log.error("Cache error: {}", e.getMessage());
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ResponseVO.fail(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Cache service error"));
   }

   @ExceptionHandler({BusinessException.class})
   public ResponseEntity<ResponseVO<Void>> handleBusinessException(BusinessException e) {
      HttpStatus status = e.getStatus() == null ? HttpStatus.BAD_REQUEST : e.getStatus();
      if (status.is5xxServerError()) {
         log.error("Business server error: {}", e.getMessage(), e);
         return ResponseEntity.status(status).body(ResponseVO.fail(status.value(), "Internal server error"));
      } else {
         return ResponseEntity.status(status).body(ResponseVO.fail(status.value(), e.getMessage()));
      }
   }

   @ExceptionHandler({Exception.class})
   public ResponseEntity<ResponseVO<Void>> handleException(Exception e) {
      log.error("Unhandled error class: {}, message: {}", e.getClass().getName(), e.getMessage(), e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ResponseVO.fail(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Internal server error"));
   }
}
