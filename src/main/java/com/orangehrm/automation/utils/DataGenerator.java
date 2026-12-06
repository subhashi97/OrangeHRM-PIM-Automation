package com.orangehrm.automation.utils;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Generates unique test data so tests never collide with each other
 * or with data already present on the shared demo site.
 */
public final class DataGenerator {

    private static final String LETTERS = "abcdefghijklmnopqrstuvwxyz";

    private DataGenerator() {
    }

    public static String randomLetters(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(LETTERS.charAt(ThreadLocalRandom.current().nextInt(LETTERS.length())));
        }
        return sb.toString();
    }

    /** e.g. uniqueName("Auto") -> "Autoqwhtzb" (letters only, safe for name fields). */
    public static String uniqueName(String prefix) {
        return prefix + randomLetters(6);
    }

    /** Exactly {@code length} characters, letters only (boundary-value tests). */
    public static String stringOfLength(int length) {
        return randomLetters(length);
    }

    /** 8-digit numeric Employee Id (field accepts max 10 characters). */
    public static String employeeId() {
        return String.valueOf(ThreadLocalRandom.current().nextInt(10_000_000, 99_999_999));
    }

    /** Username (min 5 chars) that is unique per run. */
    public static String username() {
        return "auto" + randomLetters(8);
    }
}
