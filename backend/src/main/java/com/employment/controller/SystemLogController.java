package com.employment.controller;

import com.employment.entity.SystemLog;
import com.employment.repository.SystemLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/logs")
@CrossOrigin(origins = "*")
public class SystemLogController {

    @Autowired
    private SystemLogRepository systemLogRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Map<String, Object> response = new HashMap<>();
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
            Page<SystemLog> logs = systemLogRepository.findAll(pageable);
            response.put("success", true);
            response.put("message", "获取日志列表成功");
            response.put("data", logs.getContent());
            response.put("total", logs.getTotalElements());
            response.put("page", page);
            response.put("size", size);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取日志列表失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getLogById(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            SystemLog log = systemLogRepository.findById(id).orElse(null);
            if (log == null) {
                response.put("success", false);
                response.put("message", "日志不存在");
                return ResponseEntity.status(404).body(response);
            }
            response.put("success", true);
            response.put("message", "获取日志成功");
            response.put("data", log);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取日志失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<Map<String, Object>> getLogsByUsername(@PathVariable String username) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<SystemLog> logs = systemLogRepository.findAll().stream()
                    .filter(log -> username.equals(log.getUsername()))
                    .sorted((a, b) -> {
                        if (a.getCreateTime() == null && b.getCreateTime() == null) return 0;
                        if (a.getCreateTime() == null) return 1;
                        if (b.getCreateTime() == null) return -1;
                        return b.getCreateTime().compareTo(a.getCreateTime());
                    })
                    .limit(100)
                    .toList();
            response.put("success", true);
            response.put("message", "获取用户日志成功");
            response.put("data", logs);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取用户日志失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createLog(@RequestBody SystemLog log) {
        Map<String, Object> response = new HashMap<>();
        try {
            SystemLog savedLog = systemLogRepository.save(log);
            response.put("success", true);
            response.put("message", "创建日志成功");
            response.put("data", savedLog);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建日志失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @DeleteMapping
    public ResponseEntity<Map<String, Object>> clearLogs(@RequestParam(defaultValue = "30") int days) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<SystemLog> allLogs = systemLogRepository.findAll();
            allLogs.removeIf(log -> {
                if (log.getCreateTime() == null) return true;
                long daysOld = java.time.temporal.ChronoUnit.DAYS.between(log.getCreateTime(), java.time.LocalDateTime.now());
                return daysOld < days;
            });
            systemLogRepository.deleteAll(allLogs);
            response.put("success", true);
            response.put("message", "清除" + days + "天前的日志成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "清除日志失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
