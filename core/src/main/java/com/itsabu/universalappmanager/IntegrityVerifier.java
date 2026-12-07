package com.itsabu.universalappmanager;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** SHA-256 helpers. Trusted expected values must come from a trusted source. */
public final class IntegrityVerifier {
    private IntegrityVerifier() {}

    public static String sha256(byte[] data) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return toHex(digest.digest(data));
    }

    public static String sha256File(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream input = new FileInputStream(file)) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) digest.update(buffer, 0, count);
        }
        return toHex(digest.digest());
    }

    public static boolean equalsDigest(String actual, String expected) {
        if (actual == null || expected == null) return false;
        String normalizedActual = actual.trim().toLowerCase(Locale.ROOT);
        String normalizedExpected = expected.trim().toLowerCase(Locale.ROOT);
        if (!normalizedActual.matches("[0-9a-f]{64}") || !normalizedExpected.matches("[0-9a-f]{64}")) {
            return false;
        }
        return MessageDigest.isEqual(
                normalizedActual.getBytes(StandardCharsets.US_ASCII),
                normalizedExpected.getBytes(StandardCharsets.US_ASCII));
    }

    private static String toHex(byte[] bytes) {
        StringBuilder result = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) result.append(String.format(Locale.ROOT, "%02x", value & 0xff));
        return result.toString();
    }
}
