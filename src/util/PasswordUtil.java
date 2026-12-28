package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class PasswordUtil {
    private PasswordUtil() {
    }

    /** SHA-256 dalam heksadesimal, sama dengan SHA2(x,256) di MySQL. */
    public static String hash(String teks) {
        try {
            StringBuilder hasil = new StringBuilder();
            for (byte b : MessageDigest.getInstance("SHA-256").digest(teks.getBytes(StandardCharsets.UTF_8))) {
                hasil.append(String.format("%02x", b));
            }
            return hasil.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
