package com.employment.util;

import org.springframework.util.StringUtils;
import java.util.regex.Pattern;

/**
 * Input validation utility helpers.
 */
public class ValidationUtils {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[a-zA-Z])(?=.*\\d).{6,20}$");
    private static final Pattern STUDENT_ID_PATTERN = Pattern.compile("^\\d{8,12}$");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{4,20}$");

    private static final Pattern SQLI_PATTERN = Pattern.compile(
            "(?i)(\\bunion\\s+(all\\s+)?select\\b|\\b(or|and)\\s+['\"]?\\d+['\"]?\\s*=\\s*['\"]?\\d+['\"]?|;\\s*(drop|truncate|delete|alter)\\b|--\\s|\\/\\*.*?\\*\\/|document\\.cookie)"
    );

    /** Validate email format. */
    public static boolean isValidEmail(String email) {
        if (!StringUtils.hasText(email)) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /** Validate Chinese mobile phone number format. */
    public static boolean isValidPhone(String phone) {
        if (!StringUtils.hasText(phone)) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone).matches();
    }

    /** Validate password strength (6-20 characters, must contain letters and digits). */
    public static boolean isValidPassword(String password) {
        if (!StringUtils.hasText(password)) {
            return false;
        }
        return PASSWORD_PATTERN.matcher(password).matches();
    }

    /** Validate student ID format (8-12 digits). */
    public static boolean isValidStudentId(String studentId) {
        if (!StringUtils.hasText(studentId)) {
            return false;
        }
        return STUDENT_ID_PATTERN.matcher(studentId).matches();
    }

    /** Validate username format (4-20 alphanumeric or underscore characters). */
    public static boolean isValidUsername(String username) {
        if (!StringUtils.hasText(username)) {
            return false;
        }
        return USERNAME_PATTERN.matcher(username).matches();
    }

    /** Validate string length bounds. */
    public static boolean isValidLength(String value, int minLength, int maxLength) {
        if (!StringUtils.hasText(value)) {
            return false;
        }
        int length = value.length();
        return length >= minLength && length <= maxLength;
    }

    /** Check whether a string is null or blank. */
    public static boolean isEmpty(String value) {
        return !StringUtils.hasText(value);
    }

    /** Detect common SQL injection signatures while allowing normal words like create/update/select. */
    public static boolean containsSqlInjection(String value) {
        if (!StringUtils.hasText(value)) {
            return false;
        }
        return SQLI_PATTERN.matcher(value).find();
    }

    /** Validate inclusive integer range. */
    public static boolean isValidRange(Integer value, int min, int max) {
        if (value == null) {
            return false;
        }
        return value >= min && value <= max;
    }

    /** Check whether integer value is strictly positive. */
    public static boolean isPositive(Integer value) {
        return value != null && value > 0;
    }

    /** Check whether entity ID is a positive integer. */
    public static boolean isValidId(Integer id) {
        return id != null && id > 0;
    }
}
