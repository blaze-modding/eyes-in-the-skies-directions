package com.blazecake.greg_test.satellite;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.regex.Pattern;

/** Satellite IDs look like ABCD-1234-EF56-GH789 (letters A-Z and digits 0-9). */
public class SatelliteId {

    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final Pattern FORMAT = Pattern.compile("[A-Z0-9]{4}-[A-Z0-9]{4}-[A-Z0-9]{4}-[A-Z0-9]{5}");
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generate() {
        StringBuilder id = new StringBuilder();
        int[] groups = { 4, 4, 4, 5 };

        for (int group = 0; group < groups.length; group++) {
            if (group > 0) id.append('-');
            for (int i = 0; i < groups[group]; i++) {
                id.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
            }
        }
        return id.toString();
    }

    public static String normalize(String text) {
        return text == null ? "" : text.trim()
            .toUpperCase(Locale.ROOT);
    }

    public static boolean isValid(String id) {
        return FORMAT.matcher(id)
            .matches();
    }

    private SatelliteId() {}
}
