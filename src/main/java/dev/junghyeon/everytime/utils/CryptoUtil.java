package dev.junghyeon.everytime.utils;

import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

import java.math.BigInteger;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class CryptoUtil {
    /**
     * Enumeration for hashing algorithms.
     */
    public enum Hash {
        SHA256("SHA-256", "%064x"),
        SHA512("SHA-512", "%0128x");

        public final String algorithm;
        public final String format;

        Hash(String algorithm, String format) {
            this.algorithm = algorithm;
            this.format = format;
        }
    }

    /**
     * <i>Null value</i> would be used for the <b>fallback</b> parameter.
     * <br>
     * <i>StandardCharset.UTF_8</i> would be used for the <b>charset</b> parameter.
     * @return Hashed String of the <b>input</b> parameter.
     */
    public static String hash(@NonNull Hash hash, @NonNull String input) {
        return CryptoUtil.hash(hash, input, null, StandardCharsets.UTF_8);
    }

    /**
     * <i>StandardCharset.UTF_8</i> would be used for the <b>charset</b> parameter.
     * @return Hashed String of the <b>input</b> parameter.
     */
    public static String hash(@NonNull Hash hash, @NonNull String input, @Nullable String fallback) {
        return CryptoUtil.hash(hash, input, fallback, StandardCharsets.UTF_8);
    }

    /**
     * @return Hashed String of the <b>input</b> parameter.
     */
    public static String hash(@NonNull Hash hash, @NonNull String input, @Nullable String fallback, Charset charset) {
        try {
            MessageDigest md = MessageDigest.getInstance(hash.algorithm);
            md.reset();
            md.update(input.getBytes(charset));
            return String.format(hash.format, new BigInteger(1, md.digest()));
        } catch (NoSuchAlgorithmException ignored) {
            return fallback;
        }
    }

    private CryptoUtil() {
    }
}