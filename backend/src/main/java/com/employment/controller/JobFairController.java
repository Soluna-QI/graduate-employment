package com.employment.controller;

import com.employment.entity.JobFair;
import com.employment.repository.JobFairRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/job-fairs")
@CrossOrigin(origins = "*")
public class JobFairController {

    @Autowired
    private JobFairRepository jobFairRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", jobFairRepository.findByStatusOrderByFairTimeDesc(1));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/upcoming")
    public ResponseEntity<Map<String, Object>> getUpcoming() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", jobFairRepository.findByStatusAndFairTimeAfterOrderByFairTimeAsc(1, LocalDateTime.now()));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        JobFair jobFair = jobFairRepository.findById(id).orElse(null);
        if (jobFair != null) {
            response.put("success", true);
            response.put("data", jobFair);
        } else {
            response.put("success", false);
            response.put("message", "招聘会不存在");
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody JobFair jobFair) {
        Map<String, Object> response = new HashMap<>();
        try {
            JobFair saved = jobFairRepository.save(jobFair);
            response.put("success", true);
            response.put("message", "创建成功");
            response.put("data", saved);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建失败：" + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(@PathVariable Integer id, @RequestBody JobFair jobFair) {
        Map<String, Object> response = new HashMap<>();
        try {
            jobFair.setId(id);
            JobFair updated = jobFairRepository.save(jobFair);
            response.put("success", true);
            response.put("message", "更新成功");
            response.put("data", updated);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新失败：" + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            jobFairRepository.deleteById(id);
            response.put("success", true);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除失败：" + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }
}
