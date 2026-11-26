package com.employment.controller;

import com.employment.entity.Interview;
import com.employment.service.InterviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interviews")
@CrossOrigin(origins = "*")
public class InterviewController {

    @Autowired
    private InterviewService interviewService;

    // Create an interview record
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Interview interview) {
        try {
            Interview savedInterview = interviewService.createInterview(interview);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "创建成功");
            response.put("data", savedInterview);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // List interviews for a student
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Interview>> getByStudentId(@PathVariable Integer studentId) {
        return ResponseEntity.ok(interviewService.getInterviewsByStudentId(studentId));
    }

    // List interviews for a company
    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<Interview>> getByCompanyId(@PathVariable Integer companyId) {
        return ResponseEntity.ok(interviewService.getInterviewsByCompanyId(companyId));
    }

    // List interviews by application ID
    @GetMapping("/application/{applicationId}")
    public ResponseEntity<List<Interview>> getByApplicationId(@PathVariable Integer applicationId) {
        return ResponseEntity.ok(interviewService.getInterviewsByApplicationId(applicationId));
    }

    // Update interview status
    @PutMapping("/{id}")
    public ResponseEntity<?> updateStatus(@PathVariable Integer id, @RequestBody Map<String, Integer> request) {
        try {
            Integer status = request.get("status");
            Interview updatedInterview = interviewService.updateInterviewStatus(id, status);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "更新成功");
            response.put("data", updatedInterview);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
