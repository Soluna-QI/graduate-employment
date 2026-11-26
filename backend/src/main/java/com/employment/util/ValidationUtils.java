package com.employment.util;

import org.springframework.util.StringUtils;
import java.util.regex.Pattern;

/**
 * 输入验证工具类
 */
public class ValidationUtils {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[a-zA-Z])(?=.*\\d).{6,20}$");
    private static final Pattern STUDENT_ID_PATTERN = Pattern.compile("^\\d{8,12}$");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{4,20}$");

    /**
     * 验证邮箱格式
     */
    public static boolean isValidEmail(String email) {
        if (!StringUtils.hasText(email)) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * 验证手机号格式
     */
    public static boolean isValidPhone(String phone) {
        if (!StringUtils.hasText(phone)) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone).matches();
    }

    /**
     * 验证密码强度（6-20位，必须包含字母和数字）
     */
    public static boolean isValidPassword(String password) {
        if (!StringUtils.hasText(password)) {
            return false;
        }
        return PASSWORD_PATTERN.matcher(password).matches();
    }

    /**
     * 验证学号格式（8-12位数字）
     */
    public static boolean isValidStudentId(String studentId) {
        if (!StringUtils.hasText(studentId)) {
            return false;
        }
        return STUDENT_ID_PATTERN.matcher(studentId).matches();
    }

    /**
     * 验证用户名格式（4-20位字母、数字、下划线）
     */
    public static boolean isValidUsername(String username) {
        if (!StringUtils.hasText(username)) {
            return false;
        }
        return USERNAME_PATTERN.matcher(username).matches();
    }

    /**
     * 检查字符串长度
     */
    public static boolean isValidLength(String value, int minLength, int maxLength) {
        if (!StringUtils.hasText(value)) {
            return false;
        }
        int length = value.length();
        return length >= minLength && length <= maxLength;
    }

    /**
     * 检查字符串是否为空
     */
    public static boolean isEmpty(String value) {
        return !StringUtils.hasText(value);
    }

    /**
     * 检查字符串是否包含SQL注入关键字
     */
    public static boolean containsSqlInjection(String value) {
        if (!StringUtils.hasText(value)) {
            return false;
        }

        String lowerValue = value.toLowerCase();
        String[] sqlKeywords = {
            "select", "insert", "update", "delete", "drop",
            "truncate", "alter", "create", "exec", "execute",
            "union", "script", "alert", "onerror", "onclick",
            "document.cookie", "eval(", "javascript:", "vbscript:"
        };

        for (String keyword : sqlKeywords) {
            if (lowerValue.contains(keyword)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 验证数字范围
     */
    public static boolean isValidRange(Integer value, int min, int max) {
        if (value == null) {
            return false;
        }
        return value >= min && value <= max;
    }

    /**
     * 验证是否为正数
     */
    public static boolean isPositive(Integer value) {
        return value != null && value > 0;
    }

    /**
     * 验证ID是否有效（大于0的整数）
     */
    public static boolean isValidId(Integer id) {
        return id != null && id > 0;
    }
}
