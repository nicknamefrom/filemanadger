package com.filemanadger.crypto;

public record EncryptionContext(
        long fileSizeBytes,
        String mediaType,
        int accessLevel,
        long ttlSeconds,
        String userAgent
) {
    public String deviceType() {
        return userAgent == null ? "" : userAgent;
    }
}
