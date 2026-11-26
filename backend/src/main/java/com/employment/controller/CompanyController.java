package com.employment.controller;

import com.employment.entity.Company;
import com.employment.service.CompanyService;
import com.employment.util.TokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/companies")
@CrossOrigin(origins = "*")
public class CompanyController {

    @Autowired
    private CompanyService companyService;

    @Autowired
    private TokenUtil tokenUtil;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Company company) {
        try {
            Company savedCompany = companyService.register(company);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "注册成功");
            response.put("data", savedCompany);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            String password = request.get("password");
            Company company = companyService.login(username, password);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "登录成功");
            response.put("token", tokenUtil.generateToken("company", company.getId(), company.getUsername()));
            response.put("data", company);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/profile/{id}")
    public ResponseEntity<?> getProfile(@PathVariable Integer id) {
        try {
            Company company = companyService.getCompanyById(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", company);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/profile/{id}")
    public ResponseEntity<?> updateProfile(@PathVariable Integer id, @RequestBody Company company) {
        try {
            Company updatedCompany = companyService.updateCompany(id, company);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "更新成功");
            response.put("data", updatedCompany);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Integer id, @RequestBody Map<String, Object> request) {
        try {
            Integer status = request.get("status") instanceof Number n ? n.intValue() : null;
            Company updated = companyService.updateStatus(id, status);
            return ResponseEntity.ok(Map.of("success", true, "message", "状态更新成功", "data", updated));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        try {
            companyService.deleteCompany(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "删除成功"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Company>> getAllCompanies() {
        return ResponseEntity.ok(companyService.getAllCompanies());
    }

    @GetMapping("/pending-audit")
    public ResponseEntity<?> getPendingAudit() {
        try {
            List<Company> list = companyService.getPendingAudit();
            return ResponseEntity.ok(Map.of("success", true, "data", list));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PutMapping("/audit/{id}")
    public ResponseEntity<?> auditCompany(@PathVariable Integer id, @RequestBody Map<String, Object> request) {
        try {
            Object rawStatus = request.get("audit_status");
            Integer auditStatus = rawStatus instanceof Number n ? n.intValue() : Integer.valueOf(String.valueOf(rawStatus));
            String auditRemark = request.get("audit_remark") != null ? String.valueOf(request.get("audit_remark")) : "";
            Company company = companyService.auditCompany(id, auditStatus, auditRemark);
            return ResponseEntity.ok(Map.of("success", true, "message", "审核成功", "data", company));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
