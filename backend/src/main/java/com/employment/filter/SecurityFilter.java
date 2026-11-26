package com.employment.filter;

import com.employment.util.ValidationUtils;
import com.employment.util.XssUtils;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;

/**
 * 安全过滤器 - 防止XSS、SQL注入等攻击
 */
@Component
public class SecurityFilter implements Filter {

    private static final String[] ALLOWED_PATHS = {
        "/api/students/login",
        "/api/companies/login",
        "/api/admins/login",
        "/api/teachers/login",
        "/api/positions",
        "/api/statistics",
        "/api/applications",
        "/api/favorites",
        "/api/students/register",
        "/api/companies/register",
        "/api/employment-info",
        "/api/job-fairs",
        "/api/announcements",
        "/api/guidance",
        "/api/messages",
        "/api/students/search",
        "/api/colleges",
        "/api/majors",
        "/api/classes"
    };

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String path = httpRequest.getRequestURI();

        // 检查是否是白名单路径
        boolean isAllowedPath = false;
        for (String allowedPath : ALLOWED_PATHS) {
            if (path.startsWith(allowedPath)) {
                isAllowedPath = true;
                break;
            }
        }

        // 如果不是白名单路径，检查所有参数
        if (!isAllowedPath) {
            try {
                checkRequestParameters(httpRequest);
            } catch (SecurityException e) {
                httpResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                httpResponse.setContentType("application/json;charset=UTF-8");
                httpResponse.getWriter().write(
                    "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}"
                );
                return;
            }
        }

        // 继续执行过滤器链
        chain.doFilter(request, response);
    }

    /**
     * 检查请求参数是否包含恶意内容
     */
    private void checkRequestParameters(HttpServletRequest request) {
        // 检查所有参数
        request.getParameterMap().forEach((key, values) -> {
            // 检查参数名
            if (containsMaliciousContent(key)) {
                throw new SecurityException("请求参数包含非法字符");
            }

            // 检查参数值
            for (String value : values) {
                if (StringUtils.hasText(value) && containsMaliciousContent(value)) {
                    throw new SecurityException("请求参数包含非法字符");
                }
            }
        });
    }

    /**
     * 检查字符串是否包含恶意内容
     */
    private boolean containsMaliciousContent(String value) {
        // 检查SQL注入
        if (ValidationUtils.containsSqlInjection(value)) {
            return true;
        }

        // 检查XSS攻击
        if (XssUtils.containsXss(value)) {
            return true;
        }

        return false;
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 初始化
    }

    @Override
    public void destroy() {
        // 销毁
    }
}
