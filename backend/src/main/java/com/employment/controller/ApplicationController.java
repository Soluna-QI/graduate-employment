package com.employment.controller;

import com.employment.dto.ApplicationDTO;
import com.employment.entity.Application;
import com.employment.service.ApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = "*")
public class ApplicationController {

    @Autowired
    private ApplicationService applicationService;

    // Submit a job application
    @PostMapping
    public ResponseEntity<?> apply(@RequestBody Application application) {
        try {
            Application savedApplication = applicationService.apply(application);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "投递成功");
            response.put("data", savedApplication);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // List applications for a student
    @GetMapping("/student/{studentId}")
    public ResponseEntity<?> getByStudentId(@PathVariable Integer studentId) {
        try {
            List<ApplicationDTO> applications = applicationService.getApplicationsByStudentId(studentId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取成功");
            response.put("data", applications);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取投递记录失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(response);
        }
    }

    // List applications for a company
    @GetMapping("/company/{companyId}")
    public ResponseEntity<?> getByCompanyId(@PathVariable Integer companyId) {
        try {
            List<ApplicationDTO> applications = applicationService.getApplicationsByCompanyId(companyId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取成功");
            response.put("data", applications);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取投递记录失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Update application status directly
    @PutMapping("/{id}")
    public ResponseEntity<?> updateStatus(@PathVariable Integer id, @RequestBody Map<String, Integer> request) {
        try {
            Integer status = request.get("status");
            Application updatedApplication = applicationService.updateStatus(id, status);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "更新成功");
            response.put("data", updatedApplication);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Withdraw/cancel an application
    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancel(@PathVariable Integer id) {
        try {
            applicationService.cancelApplication(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "取消成功");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // ========== Workflow Action Endpoints ==========

    // Mark application as viewed by company
    @PutMapping("/{id}/view")
    public ResponseEntity<?> view(@PathVariable Integer id) {
        try {
            Application updatedApplication = applicationService.viewApplication(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "查看成功");
            response.put("data", updatedApplication);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Send interview invitation
    @PutMapping("/{id}/invite")
    public ResponseEntity<?> invite(@PathVariable Integer id) {
        try {
            Application updatedApplication = applicationService.inviteInterview(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "已发送面试邀请");
            response.put("data", updatedApplication);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Reject application by company
    @PutMapping("/{id}/reject")
    public ResponseEntity<?> reject(@PathVariable Integer id) {
        try {
            Application updatedApplication = applicationService.rejectApplication(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "已拒绝该投递");
            response.put("data", updatedApplication);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Student accepts interview invitation
    @PutMapping("/{id}/accept")
    public ResponseEntity<?> accept(@PathVariable Integer id) {
        try {
            Application updatedApplication = applicationService.acceptInterview(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "已接受面试邀请");
            response.put("data", updatedApplication);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Student declines interview invitation
    @PutMapping("/{id}/reject-interview")
    public ResponseEntity<?> rejectInterview(@PathVariable Integer id) {
        try {
            Application updatedApplication = applicationService.rejectInterview(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "已拒绝面试邀请");
            response.put("data", updatedApplication);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Hire applicant and sync employment record
    @PutMapping("/{id}/hire")
    public ResponseEntity<?> hire(@PathVariable Integer id) {
        try {
            Application updatedApplication = applicationService.hireStudent(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "已录用该学生");
            response.put("data", updatedApplication);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
