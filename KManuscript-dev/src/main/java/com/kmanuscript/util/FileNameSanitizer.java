package com.kmanuscript.util;

import java.util.regex.Pattern;

public final class FileNameSanitizer {

    // Windows reserved characters: \ / : * ? " < > |
    private static final Pattern INVALID_CHARS = Pattern.compile("[\\\\/:*?\"<>|]");
    // Windows reserved names
    private static final Pattern RESERVED_NAMES = Pattern.compile(
            "^(CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9])$", Pattern.CASE_INSENSITIVE);
    // Collapse multiple dots or spaces
    private static final Pattern MULTI_DOT = Pattern.compile("\\.{2,}");
    private static final Pattern MULTI_SPACE = Pattern.compile("\\s+");

    private FileNameSanitizer() {}

    public static String sanitize(String name) {
        if (name == null || name.isBlank()) {
            return "untitled";
        }

        String sanitized = name.trim();

        // Replace invalid characters with underscore
        sanitized = INVALID_CHARS.matcher(sanitized).replaceAll("_");

        // Collapse multiple dots (avoid ".." paths)
        sanitized = MULTI_DOT.matcher(sanitized).replaceAll(".");

        // Collapse multiple spaces
        sanitized = MULTI_SPACE.matcher(sanitized).replaceAll(" ");

        // Trim trailing dots and spaces (Windows limitation)
        sanitized = sanitized.replaceAll("[. ]+$", "");

        // Check reserved names and append underscore if needed
        if (RESERVED_NAMES.matcher(sanitized).matches()) {
            sanitized += "_";
        }

        // Prevent empty result
        if (sanitized.isEmpty()) {
            sanitized = "untitled";
        }

        // Limit length to avoid path-too-long issues
        if (sanitized.length() > 200) {
            sanitized = sanitized.substring(0, 200).trim();
        }

        return sanitized;
    }
}
