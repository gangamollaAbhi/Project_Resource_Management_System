package com.prms.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public final class PasswordUtil {

    private static final BCryptPasswordEncoder ENCODER =
            new BCryptPasswordEncoder();

    private PasswordUtil() {
    }

    public static String encryptPassword(
            String password) {

        return ENCODER.encode(password);
    }

    public static boolean matches(
            String rawPassword,
            String encodedPassword) {

        return ENCODER.matches(
                rawPassword,
                encodedPassword);
    }
}