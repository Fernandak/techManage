package com.techmanage.security;

import org.springframework.test.context.DynamicPropertyRegistry;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

// Synthetic public test fixtures only. Never accept these as production credentials.
public final class TestCredentials {
    public static final String READER="11".repeat(32);
    public static final String EDITOR="22".repeat(32);
    public static final String ADMIN="33".repeat(32);
    private TestCredentials() {}
    public static void configure(DynamicPropertyRegistry registry) {
        registry.add("techmanage.api.reader-sha256",()->hash(READER));
        registry.add("techmanage.api.editor-sha256",()->hash(EDITOR));
        registry.add("techmanage.api.admin-sha256",()->hash(ADMIN));
    }
    public static String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.US_ASCII)));
        } catch(NoSuchAlgorithmException ex) { throw new IllegalStateException(ex); }
    }
}
