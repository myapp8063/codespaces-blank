package com.seleniumide.ui.utils;

import java.util.Base64;

public class EncryptionUtil {

    public static String encrypt(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        return Base64.getEncoder().encodeToString(value.getBytes());
    }

    public static String decrypt(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        try {
            byte[] decodedBytes = Base64.getDecoder().decode(value);
            return new String(decodedBytes);
        } catch (IllegalArgumentException e) {
            // If the string is not a valid Base64, return it as is.
            return value;
        }
    }
}