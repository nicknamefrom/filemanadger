package com.filemanadger.crypto;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;

@Component
public class GostEncryptionStrategy implements EncryptionStrategy {

    private static final int IV_LENGTH = 8;
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public EncryptionAlgorithm algorithm() {
        return EncryptionAlgorithm.GOST_28147_89;
    }

    @Override
    public int ivLength() {
        return IV_LENGTH;
    }

    @Override
    public byte[] generateIv() {
        byte[] iv = new byte[IV_LENGTH];
        RANDOM.nextBytes(iv);
        return iv;
    }

    @Override
    public Cipher createEncryptCipher(byte[] key, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance("GOST28147/CTR/NoPadding", BouncyCastleProvider.PROVIDER_NAME);
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "GOST28147"), new IvParameterSpec(iv));
        return cipher;
    }

    @Override
    public Cipher createDecryptCipher(byte[] key, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance("GOST28147/CTR/NoPadding", BouncyCastleProvider.PROVIDER_NAME);
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "GOST28147"), new IvParameterSpec(iv));
        return cipher;
    }
}
