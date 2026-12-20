package com.filemanadger.crypto;

import javax.crypto.Cipher;
import javax.crypto.CipherInputStream;
import javax.crypto.CipherOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public interface EncryptionStrategy {

    EncryptionAlgorithm algorithm();

    int ivLength();

    byte[] generateIv();

    Cipher createEncryptCipher(byte[] key, byte[] iv) throws Exception;

    Cipher createDecryptCipher(byte[] key, byte[] iv) throws Exception;

    default CipherOutputStream encryptingStream(OutputStream out, byte[] key, byte[] iv) throws Exception {
        return new CipherOutputStream(out, createEncryptCipher(key, iv));
    }

    default CipherInputStream decryptingStream(InputStream in, byte[] key, byte[] iv) throws Exception {
        return new CipherInputStream(in, createDecryptCipher(key, iv));
    }
}
