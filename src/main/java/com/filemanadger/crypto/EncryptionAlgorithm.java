package com.filemanadger.crypto;

public enum EncryptionAlgorithm {
    AES_256_GCM("AES-256-GCM"),
    GOST_28147_89("GOST-28147-89"),
    CHACHA20_POLY1305("ChaCha20-Poly1305");

    private final String displayName;

    EncryptionAlgorithm(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
