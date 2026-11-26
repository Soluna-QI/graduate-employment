package com.employment.controller;

import com.employment.entity.Admin;
import com.employment.repository.AdminRepository;
import com.employment.util.PasswordUtil;
import com.employment.util.TokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admins")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordUtil passwordUtil;

    @Autowired
    private TokenUtil tokenUtil;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        Admin admin = adminRepository.findByUsername(username).orElse(null);

        Map<String, Object> response = new HashMap<>();
        if (admin != null && !Integer.valueOf(0).equals(admin.getStatus())
                && passwordUtil.matches(password, admin.getPassword())) {
            if (passwordUtil.needsUpgrade(admin.getPassword())) {
                admin.setPassword(passwordUtil.encode(password));
                adminRepository.save(admin);
            }
            response.put("success", true);
            response.put("message", "登录成功");
            response.put("token", tokenUtil.generateToken("admin", admin.getId(), admin.getUsername()));
            Map<String, Object> data = new HashMap<>();
            data.put("id", admin.getId());
            data.put("username", admin.getUsername());
            data.put("name", admin.getName());
            data.put("phone", admin.getPhone());
            data.put("email", admin.getEmail());
            data.put("status", admin.getStatus());
            response.put("data", data);
        } else {
            response.put("success", false);
            response.put("message", "用户名或密码错误");
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", adminRepository.findAll());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody Admin admin) {
        Map<String, Object> response = new HashMap<>();
        try {
            admin.setPassword(passwordUtil.encode(admin.getPassword()));
            Admin saved = adminRepository.save(admin);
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
    public ResponseEntity<Map<String, Object>> update(@PathVariable Integer id, @RequestBody Admin admin) {
        Map<String, Object> response = new HashMap<>();
        try {
            Admin existing = adminRepository.findById(id).orElse(null);
            if (existing == null) {
                response.put("success", false);
                response.put("message", "管理员不存在");
                return ResponseEntity.status(404).body(response);
            }
            if (admin.getName() != null) existing.setName(admin.getName());
            if (admin.getPhone() != null) existing.setPhone(admin.getPhone());
            if (admin.getEmail() != null) existing.setEmail(admin.getEmail());
            if (admin.getStatus() != null) existing.setStatus(admin.getStatus());
            if (StringUtils.hasText(admin.getPassword())) {
                existing.setPassword(passwordUtil.encode(admin.getPassword()));
            }
            Admin updated = adminRepository.save(existing);
            response.put("success", true);
            response.put("message", "更新成功");
            response.put("data", updated);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新失败：" + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updateStatus(@PathVariable Integer id, @RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        Admin existing = adminRepository.findById(id).orElse(null);
        if (existing == null) {
            response.put("success", false);
            response.put("message", "管理员不存在");
            return ResponseEntity.status(404).body(response);
        }
        if (request.get("status") instanceof Number statusNum) {
            existing.setStatus(statusNum.intValue());
        }
        response.put("success", true);
        response.put("message", "状态更新成功");
        response.put("data", adminRepository.save(existing));
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            adminRepository.deleteById(id);
            response.put("success", true);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除失败：" + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }
}
