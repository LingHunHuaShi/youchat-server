package com.zzh.youchatbackend.module.ws;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonInclude(Include.NON_NULL)
public class WsFrame {
   private String type;
   private String requestId;
   private Object payload;

   public static WsFrame.WsFrameBuilder builder() {
      return new WsFrame.WsFrameBuilder();
   }

   public String getType() {
      return this.type;
   }

   public String getRequestId() {
      return this.requestId;
   }

   public Object getPayload() {
      return this.payload;
   }

   public void setType(final String type) {
      this.type = type;
   }

   public void setRequestId(final String requestId) {
      this.requestId = requestId;
   }

   public void setPayload(final Object payload) {
      this.payload = payload;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof WsFrame other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$type = this.getType();
         Object other$type = other.getType();
         if (this$type == null ? other$type == null : this$type.equals(other$type)) {
            Object this$requestId = this.getRequestId();
            Object other$requestId = other.getRequestId();
            if (this$requestId == null ? other$requestId == null : this$requestId.equals(other$requestId)) {
               Object this$payload = this.getPayload();
               Object other$payload = other.getPayload();
               return this$payload == null ? other$payload == null : this$payload.equals(other$payload);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   protected boolean canEqual(final Object other) {
      return other instanceof WsFrame;
   }

   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $type = this.getType();
      result = result * 59 + ($type == null ? 43 : $type.hashCode());
      Object $requestId = this.getRequestId();
      result = result * 59 + ($requestId == null ? 43 : $requestId.hashCode());
      Object $payload = this.getPayload();
      return result * 59 + ($payload == null ? 43 : $payload.hashCode());
   }

   @Override
   public String toString() {
      return "WsFrame(type=" + this.getType() + ", requestId=" + this.getRequestId() + ", payload=" + this.getPayload() + ")";
   }

   public WsFrame() {
   }

   public WsFrame(final String type, final String requestId, final Object payload) {
      this.type = type;
      this.requestId = requestId;
      this.payload = payload;
   }

   public static class WsFrameBuilder {
      private String type;
      private String requestId;
      private Object payload;

      WsFrameBuilder() {
      }

      public WsFrame.WsFrameBuilder type(final String type) {
         this.type = type;
         return this;
      }

      public WsFrame.WsFrameBuilder requestId(final String requestId) {
         this.requestId = requestId;
         return this;
      }

      public WsFrame.WsFrameBuilder payload(final Object payload) {
         this.payload = payload;
         return this;
      }

      public WsFrame build() {
         return new WsFrame(this.type, this.requestId, this.payload);
      }

      @Override
      public String toString() {
         return "WsFrame.WsFrameBuilder(type=" + this.type + ", requestId=" + this.requestId + ", payload=" + this.payload + ")";
      }
   }
}
