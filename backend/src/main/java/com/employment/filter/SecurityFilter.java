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
 * Security servlet filter that checks request parameters against XSS and SQL injection patterns.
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

        // Skip parameter inspection for allowlisted routes
        boolean isAllowedPath = false;
        for (String allowedPath : ALLOWED_PATHS) {
            if (path.startsWith(allowedPath)) {
                isAllowedPath = true;
                break;
            }
        }

        // Validate query/form parameters for non-allowlisted paths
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

        // Proceed down the filter chain
        chain.doFilter(request, response);
    }

    /** Inspect all query/form parameter names and values for suspicious payloads. */
    private void checkRequestParameters(HttpServletRequest request) {
        request.getParameterMap().forEach((key, values) -> {
            // Validate parameter name
            if (containsMaliciousContent(key)) {
                throw new SecurityException("请求参数包含非法字符");
            }

            // Validate parameter values
            for (String value : values) {
                if (StringUtils.hasText(value) && containsMaliciousContent(value)) {
                    throw new SecurityException("请求参数包含非法字符");
                }
            }
        });
    }

    /** Return true if a parameter string matches SQLi or XSS rules. */
    private boolean containsMaliciousContent(String value) {
        if (ValidationUtils.containsSqlInjection(value)) {
            return true;
        }
        if (XssUtils.containsXss(value)) {
            return true;
        }
        return false;
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // No initialization required
    }

    @Override
    public void destroy() {
        // No cleanup required
    }
}
