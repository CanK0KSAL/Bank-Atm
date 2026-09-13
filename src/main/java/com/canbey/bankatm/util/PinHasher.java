package com.canbey.bankatm.util;

import com.canbey.bankatm.exception.ValidationException;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class PinHasher {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int SALT_LENGTH = 16;
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;

    private PinHasher() {
    }

    public static String hash(String rawPin) {
        validatePinFormat(rawPin);

        byte[] salt = new byte[SALT_LENGTH];
        SECURE_RANDOM.nextBytes(salt);

        byte[] hash = pbkdf2(rawPin.toCharArray(), salt);

        return ITERATIONS + ":" +
                Base64.getEncoder().encodeToString(salt) + ":" +
                Base64.getEncoder().encodeToString(hash);
    }

    public static boolean matches(String rawPin, String storedValue) {
        validatePinFormat(rawPin);

        if (storedValue == null || storedValue.isBlank()) {
            throw new ValidationException("Stored PIN hash is missing.");
        }

        String[] parts = storedValue.split(":");
        if (parts.length != 3) {
            throw new ValidationException("Stored PIN hash format is invalid.");
        }

        try {
            int iterations = Integer.parseInt(parts[0]);
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[2]);

            byte[] actualHash = pbkdf2(rawPin.toCharArray(), salt, iterations);

            return MessageDigest.isEqual(expectedHash, actualHash);
        } catch (NumberFormatException ex) {
            throw new ValidationException("Stored PIN hash iteration format is invalid.");
        }
    }

    public static void validatePinFormat(String rawPin) {
        if (rawPin == null || !rawPin.matches("\\d{4}")) {
            throw new ValidationException("PIN must be exactly 4 digits.");
        }
    }

    private static byte[] pbkdf2(char[] pinChars, byte[] salt) {
        return pbkdf2(pinChars, salt, ITERATIONS);
    }

    private static byte[] pbkdf2(char[] pinChars, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(pinChars, salt, iterations, KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return factory.generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("PIN hashing failed.", ex);
        }
    }
}