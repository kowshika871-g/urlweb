package com.examportal.util;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

public class TokenGenerator {

    private static final SecureRandom secureRandom = new SecureRandom();
    private static final Base64.Encoder base64Encoder = Base64.getUrlEncoder().withoutPadding();

    /**
     * Generates a secure random access token
     * @return A URL-safe base64 encoded token
     */
    public static String generateAccessToken() {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        return base64Encoder.encodeToString(randomBytes);
    }

    /**
     * Generates a UUID-based token
     * @return A UUID string without hyphens
     */
    public static String generateUUIDToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
