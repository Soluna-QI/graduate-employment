package com.employment.util;

import org.springframework.util.StringUtils;

import java.util.regex.Pattern;

/**
 * XSS sanitization and detection helpers.
 */
public class XssUtils {

    private static final Pattern[] XSS_PATTERNS = {
            Pattern.compile("<script[^>]*>.*?</script>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL),
            Pattern.compile("<\\s*script", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<\\s*iframe", Pattern.CASE_INSENSITIVE),
            Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE),
            Pattern.compile("vbscript:", Pattern.CASE_INSENSITIVE),
            Pattern.compile("eval\\s*\\(", Pattern.CASE_INSENSITIVE),
            Pattern.compile("expression\\s*\\(", Pattern.CASE_INSENSITIVE),
            Pattern.compile("on(load|error|click|mouseover|focus|blur)\\s*=", Pattern.CASE_INSENSITIVE)
    };

    /** Sanitize potentially unsafe HTML/JS strings. */
    public static String cleanXss(String value) {
        if (!StringUtils.hasText(value)) {
            return value;
        }

        String cleanValue = value;

        // Escape angle brackets
        cleanValue = cleanValue.replaceAll("<", "&lt;");
        cleanValue = cleanValue.replaceAll(">", "&gt;");

        // Strip matching XSS patterns
        for (Pattern pattern : XSS_PATTERNS) {
            cleanValue = pattern.matcher(cleanValue).replaceAll("");
        }

        return cleanValue;
    }

    /** Escape SQL quotes and backslashes for raw storage. */
    public static String cleanForDb(String value) {
        if (!StringUtils.hasText(value)) {
            return value;
        }

        String cleanValue = value;

        // Escape SQL-sensitive characters
        cleanValue = cleanValue.replaceAll("'", "''");
        cleanValue = cleanValue.replaceAll("\"", "\"\"");
        cleanValue = cleanValue.replaceAll("\\\\", "\\\\\\\\");

        return cleanValue;
    }

    /** Check whether input matches any XSS signature. */
    public static boolean containsXss(String value) {
        if (!StringUtils.hasText(value)) {
            return false;
        }

        for (Pattern pattern : XSS_PATTERNS) {
            if (pattern.matcher(value).find()) {
                return true;
            }
        }

        return false;
    }

    /** Trim and sanitize user-supplied form input. */
    public static String sanitizeInput(String value) {
        if (!StringUtils.hasText(value)) {
            return value;
        }

        // Trim leading and trailing whitespace
        String cleanValue = value.trim();

        // Remove unsafe script fragments
        cleanValue = cleanXss(cleanValue);

        return cleanValue;
    }
}
