package com.employment.util;

import org.springframework.util.StringUtils;

import java.util.regex.Pattern;

/**
 * XSS防护工具类
 */
public class XssUtils {

    private static final Pattern[] XSS_PATTERNS = {
            // 脚本标签
            Pattern.compile("<script[^>]*>.*?</script>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("src[\r\n]*=[\r\n]*\\\'(.*?)\\\'", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
            Pattern.compile("src[\r\n]*=[\r\n]*\\\"(.*?)\\\"", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
            // JavaScript事件
            Pattern.compile("eval\\((.*?)\\)", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
            Pattern.compile("expression\\((.*?)\\)", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
            Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE),
            Pattern.compile("vbscript:", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onload(.*?)=", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
            Pattern.compile("onerror(.*?)=", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
            Pattern.compile("onclick(.*?)=", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
            Pattern.compile("onmouseover(.*?)=", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
            Pattern.compile("onfocus(.*?)=", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
            Pattern.compile("onblur(.*?)=", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
            // 特殊字符
            Pattern.compile("<", Pattern.MULTILINE | Pattern.DOTALL),
            Pattern.compile(">", Pattern.MULTILINE | Pattern.DOTALL),
            Pattern.compile("\\(", Pattern.MULTILINE | Pattern.DOTALL),
            Pattern.compile("\\)", Pattern.MULTILINE | Pattern.DOTALL),
            Pattern.compile("\"", Pattern.MULTILINE | Pattern.DOTALL),
            Pattern.compile("'", Pattern.MULTILINE | Pattern.DOTALL),
            // SQL注入相关
            Pattern.compile("(?i)(select|update|delete|insert|drop|truncate|alter|create|exec|execute|union)\\s+", Pattern.MULTILINE | Pattern.DOTALL)
    };

    /**
     * 清理XSS攻击字符串
     */
    public static String cleanXss(String value) {
        if (!StringUtils.hasText(value)) {
            return value;
        }

        String cleanValue = value;

        // 移除HTML标签
        cleanValue = cleanValue.replaceAll("<", "&lt;");
        cleanValue = cleanValue.replaceAll(">", "&gt;");

        // 移除JavaScript关键字
        for (Pattern pattern : XSS_PATTERNS) {
            cleanValue = pattern.matcher(cleanValue).replaceAll("");
        }

        return cleanValue;
    }

    /**
     * 清理字符串中的危险字符（用于数据库存储）
     */
    public static String cleanForDb(String value) {
        if (!StringUtils.hasText(value)) {
            return value;
        }

        String cleanValue = value;

        // 移除SQL注入相关的危险字符
        cleanValue = cleanValue.replaceAll("'", "''");
        cleanValue = cleanValue.replaceAll("\"", "\"\"");
        cleanValue = cleanValue.replaceAll("\\\\", "\\\\\\\\");

        return cleanValue;
    }

    /**
     * 验证是否包含XSS攻击代码
     */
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

    /**
     * 清理用户输入（主要用于登录、注册等场景）
     */
    public static String sanitizeInput(String value) {
        if (!StringUtils.hasText(value)) {
            return value;
        }

        // 去除首尾空格
        String cleanValue = value.trim();

        // 移除危险字符
        cleanValue = cleanValue.replaceAll("<", "");
        cleanValue = cleanValue.replaceAll(">", "");
        cleanValue = cleanValue.replaceAll("\"", "");
        cleanValue = cleanValue.replaceAll("'", "");
        cleanValue = cleanValue.replaceAll(";", "");
        cleanValue = cleanValue.replaceAll("--", "");

        return cleanValue;
    }
}
