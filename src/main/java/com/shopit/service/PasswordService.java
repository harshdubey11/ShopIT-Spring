package com.shopit.service;

import org.springframework.stereotype.Service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

/**
 * Replicates Node.js crypto.pbkdf2:
 *   crypto.pbkdf2(password, salt, 310000, 32, 'sha256', callback)
 */
@Service
public class PasswordService {

    private static final int ITERATIONS = 310000;
    private static final int KEY_LENGTH = 32 * 8; // 32 bytes in bits
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";

    public byte[] generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return salt;
    }

    public String hashPassword(String password, byte[] salt)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
        SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
        byte[] hash = factory.generateSecret(spec).getEncoded();
        spec.clearPassword();
        return Base64.getEncoder().encodeToString(hash);
    }

    public boolean verifyPassword(String rawPassword, String storedHashBase64, String storedSaltBase64)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        byte[] salt = Base64.getDecoder().decode(storedSaltBase64);
        String newHash = hashPassword(rawPassword, salt);
        return newHash.equals(storedHashBase64);
    }

    public String encodeSalt(byte[] salt) {
        return Base64.getEncoder().encodeToString(salt);
    }
}
