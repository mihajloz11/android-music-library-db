package com.mihajlo.musiclibrarydb.util;

import android.util.Base64;
import java.security.MessageDigest;
import java.security.SecureRandom;

public final class Hashing {
    private static final SecureRandom RNG = new SecureRandom();
    private Hashing() {}

    public static String randomSalt() {
        byte[] b = new byte[16];
        RNG.nextBytes(b);
        // NO_WRAP da nema \n
        return Base64.encodeToString(b, Base64.NO_WRAP);
    }

    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] out = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder(out.length * 2);
            for (byte x : out) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
