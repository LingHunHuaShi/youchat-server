package com.zzh.youchatbackend.module.push.sender;

public enum PushResult {
   /** Delivered to the provider. */
   OK,
   /** Token is no longer valid; caller should delete the device. */
   INVALID_TOKEN,
   /** Provider not configured on this server. */
   NOT_CONFIGURED,
   /** Transient / unknown error. */
   ERROR
}
