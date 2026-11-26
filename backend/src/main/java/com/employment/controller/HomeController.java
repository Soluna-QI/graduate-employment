package com.employment.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.Map;

@Controller
public class HomeController {

    // Health check endpoint
    @GetMapping("/health")
    @ResponseBody
    public Map<String, Object> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("timestamp", System.currentTimeMillis());
        response.put("app", "毕业生就业管理系统");
        return response;
    }

    // API metadata endpoint
    @GetMapping("/api/info")
    @ResponseBody
    public Map<String, Object> apiInfo() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "欢迎使用毕业生就业管理系统");
        response.put("version", "1.0.0");
        response.put("status", "running");

        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("学生相关", "/api/students/*");
        endpoints.put("企业相关", "/api/companies/*");
        endpoints.put("职位相关", "/api/positions/*");
        endpoints.put("投递相关", "/api/applications/*");
        endpoints.put("面试相关", "/api/interviews/*");

        Map<String, String> links = new HashMap<>();
        links.put("前端地址", "http://localhost:8080/");
        links.put("后端API", "http://localhost:8080/api");

        response.put("endpoints", endpoints);
        response.put("links", links);

        return response;
    }

    // Forward SPA frontend routes to index.html
    @GetMapping(value = {"/login", "/register", "/positions", "/positions/{id}", "/student/dashboard", "/company/dashboard"})
    public String forwardToIndex() {
        return "forward:/index.html";
    }
}
