package com.zzh.youchatbackend.common.token;

public record TokenPrincipal(String uid, String jti, long expiresAtEpochSeconds) {
}
