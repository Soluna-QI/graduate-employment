package com.employment.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Handle 404 Not Found errors
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(NoHandlerFoundException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("error", "404 Not Found");
        response.put("message", "请求的资源不存在: " + ex.getRequestURL());
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    // Handle business runtime exceptions
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("error", "Business Error");
        response.put("message", ex.getMessage());
        response.put("timestamp", System.currentTimeMillis());

        ex.printStackTrace();

        return ResponseEntity.badRequest().body(response);
    }

    // Handle unexpected server exceptions (HTTP 500)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("error", "500 Internal Server Error");
        response.put("message", "服务器内部错误: " + ex.getMessage());
        response.put("detail", ex.getClass().getSimpleName());
        response.put("timestamp", System.currentTimeMillis());

        System.err.println("========================================");
        System.err.println("Unexpected internal server error:");
        System.err.println("========================================");
        ex.printStackTrace();
        System.err.println("========================================");

        return ResponseEntity.internalServerError().body(response);
    }
}
