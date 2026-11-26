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

    // 投递简历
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

    // 获取学生的投递记录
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

    // 获取企业的投递记录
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

    // 更新投递状态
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

    // 取消投递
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

    // ========== 以下是具体的业务操作接口 ==========

    // 企业查看简历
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

    // 企业邀请面试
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

    // 企业拒绝投递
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

    // 学生接受面试邀请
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

    // 企业录用学生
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
