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

    // 处理404错误
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(NoHandlerFoundException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("error", "404 Not Found");
        response.put("message", "请求的资源不存在: " + ex.getRequestURL());
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    // 处理运行时异常
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("error", "Business Error");
        response.put("message", ex.getMessage());
        response.put("timestamp", System.currentTimeMillis());

        // 打印堆栈信息到控制台
        ex.printStackTrace();

        return ResponseEntity.badRequest().body(response);
    }

    // 处理所有异常（包括500错误）
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("error", "500 Internal Server Error");
        response.put("message", "服务器内部错误: " + ex.getMessage());
        response.put("detail", ex.getClass().getSimpleName());
        response.put("timestamp", System.currentTimeMillis());

        // 打印完整的堆栈信息到控制台
        System.err.println("========================================");
        System.err.println("服务器内部错误:");
        System.err.println("========================================");
        ex.printStackTrace();
        System.err.println("========================================");

        return ResponseEntity.internalServerError().body(response);
    }
}
