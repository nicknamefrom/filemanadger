package com.filemanadger.crypto;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.util.HexFormat;

@Service
public class MasterKeyService {

    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_BITS = 128;

    @Value("${app.crypto.master-key}")
    private String masterKeyHex;

    private byte[] masterKey;

    @PostConstruct
    void init() {
        masterKey = HexFormat.of().parseHex(masterKeyHex.trim());
        if (masterKey.length != 32) {
            throw new IllegalStateException("MASTER_KEY must be 32 bytes (64 hex chars)");
        }
    }

    public byte[] generateFileKey() {
        byte[] key = new byte[32];
        new java.security.SecureRandom().nextBytes(key);
        return key;
    }

    /** Wraps file key: [12-byte IV][ciphertext+tag] */
    public byte[] wrapKey(byte[] fileKey) throws Exception {
        byte[] iv = new byte[GCM_IV_LENGTH];
        new java.security.SecureRandom().nextBytes(iv);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(masterKey, "AES"), new GCMParameterSpec(GCM_TAG_BITS, iv));
        byte[] encrypted = cipher.doFinal(fileKey);
        byte[] result = new byte[iv.length + encrypted.length];
        System.arraycopy(iv, 0, result, 0, iv.length);
        System.arraycopy(encrypted, 0, result, iv.length, encrypted.length);
        return result;
    }

    public byte[] unwrapKey(byte[] wrapped) throws Exception {
        if (wrapped.length < GCM_IV_LENGTH + 16) {
            throw new IllegalArgumentException("Invalid wrapped key");
        }
        byte[] iv = new byte[GCM_IV_LENGTH];
        System.arraycopy(wrapped, 0, iv, 0, GCM_IV_LENGTH);
        byte[] ciphertext = new byte[wrapped.length - GCM_IV_LENGTH];
        System.arraycopy(wrapped, GCM_IV_LENGTH, ciphertext, 0, ciphertext.length);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(masterKey, "AES"), new GCMParameterSpec(GCM_TAG_BITS, iv));
        return cipher.doFinal(ciphertext);
    }
}
