package by.bntu.dealership.security;

import by.bntu.dealership.exception.DealershipException;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class PasswordHasher {
    private static final int ITERATIONS = 120_000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;
    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordData hash(char[] password) {
        byte[] salt = new byte[SALT_LENGTH];
        secureRandom.nextBytes(salt);
        return new PasswordData(encode(derive(password, salt)), encode(salt));
    }

    public boolean matches(char[] password, String expectedHash, String encodedSalt) {
        byte[] actual = derive(password, decode(encodedSalt));
        return MessageDigest.isEqual(actual, decode(expectedHash));
    }

    private byte[] derive(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new DealershipException("Не удалось обработать пароль", e);
        } finally {
            spec.clearPassword();
        }
    }

    private String encode(byte[] value) {
        return Base64.getEncoder().encodeToString(value);
    }

    private byte[] decode(String value) {
        return Base64.getDecoder().decode(value);
    }

    public record PasswordData(String hash, String salt) {
    }
}

