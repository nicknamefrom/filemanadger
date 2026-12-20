package com.filemanadger.crypto;

import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;

@Component
public class ChaCha20EncryptionStrategy implements EncryptionStrategy {

    private static final int NONCE_LENGTH = 12;
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public EncryptionAlgorithm algorithm() {
        return EncryptionAlgorithm.CHACHA20_POLY1305;
    }

    @Override
    public int ivLength() {
        return NONCE_LENGTH;
    }

    @Override
    public byte[] generateIv() {
        byte[] nonce = new byte[NONCE_LENGTH];
        RANDOM.nextBytes(nonce);
        return nonce;
    }

    @Override
    public Cipher createEncryptCipher(byte[] key, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance("ChaCha20-Poly1305");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "ChaCha20"), new IvParameterSpec(iv));
        return cipher;
    }

    @Override
    public Cipher createDecryptCipher(byte[] key, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance("ChaCha20-Poly1305");
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "ChaCha20"), new IvParameterSpec(iv));
        return cipher;
    }
}
