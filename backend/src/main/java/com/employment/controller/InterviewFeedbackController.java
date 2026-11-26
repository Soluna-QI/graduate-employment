package com.employment.controller;

import com.employment.entity.InterviewFeedback;
import com.employment.repository.InterviewFeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interview-feedback")
@CrossOrigin(origins = "*")
public class InterviewFeedbackController {

    @Autowired
    private InterviewFeedbackRepository interviewFeedbackRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", interviewFeedbackRepository.findAll());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/application/{applicationId}")
    public ResponseEntity<Map<String, Object>> getByApplication(@PathVariable Integer applicationId) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", interviewFeedbackRepository.findByApplicationIdOrderByCreateTimeDesc(applicationId));
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody InterviewFeedback feedback) {
        Map<String, Object> response = new HashMap<>();
        try {
            InterviewFeedback saved = interviewFeedbackRepository.save(feedback);
            response.put("success", true);
            response.put("message", "提交成功");
            response.put("data", saved);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "提交失败：" + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(@PathVariable Integer id, @RequestBody InterviewFeedback feedback) {
        Map<String, Object> response = new HashMap<>();
        try {
            feedback.setId(id);
            InterviewFeedback updated = interviewFeedbackRepository.save(feedback);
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
            interviewFeedbackRepository.deleteById(id);
            response.put("success", true);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除失败：" + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }
}
