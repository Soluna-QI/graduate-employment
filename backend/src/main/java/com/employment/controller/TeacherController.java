package com.employment.controller;

import com.employment.entity.Teacher;
import com.employment.repository.TeacherRepository;
import com.employment.util.PasswordUtil;
import com.employment.util.TokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/teachers")
@CrossOrigin(origins = "*")
public class TeacherController {

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private PasswordUtil passwordUtil;

    @Autowired
    private TokenUtil tokenUtil;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        Teacher teacher = teacherRepository.findByUsername(username).orElse(null);

        Map<String, Object> response = new HashMap<>();
        if (teacher != null && !Integer.valueOf(0).equals(teacher.getStatus())
                && passwordUtil.matches(password, teacher.getPassword())) {
            if (passwordUtil.needsUpgrade(teacher.getPassword())) {
                teacher.setPassword(passwordUtil.encode(password));
                teacherRepository.save(teacher);
            }
            response.put("success", true);
            response.put("message", "登录成功");
            response.put("token", tokenUtil.generateToken("teacher", teacher.getId(), teacher.getUsername()));
            Map<String, Object> data = new HashMap<>();
            data.put("id", teacher.getId());
            data.put("username", teacher.getUsername());
            data.put("name", teacher.getName());
            data.put("department", teacher.getDepartment());
            data.put("phone", teacher.getPhone());
            data.put("email", teacher.getEmail());
            data.put("college_id", teacher.getCollegeId());
            data.put("college_name", teacher.getCollegeName());
            data.put("status", teacher.getStatus());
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
        response.put("data", teacherRepository.findAll());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody Teacher teacher) {
        Map<String, Object> response = new HashMap<>();
        try {
            teacher.setPassword(passwordUtil.encode(teacher.getPassword()));
            Teacher saved = teacherRepository.save(teacher);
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
    public ResponseEntity<Map<String, Object>> update(@PathVariable Integer id, @RequestBody Teacher teacher) {
        Map<String, Object> response = new HashMap<>();
        try {
            Teacher existing = teacherRepository.findById(id).orElse(null);
            if (existing == null) {
                response.put("success", false);
                response.put("message", "教师不存在");
                return ResponseEntity.status(404).body(response);
            }
            if (teacher.getName() != null) existing.setName(teacher.getName());
            if (teacher.getDepartment() != null) existing.setDepartment(teacher.getDepartment());
            if (teacher.getPhone() != null) existing.setPhone(teacher.getPhone());
            if (teacher.getEmail() != null) existing.setEmail(teacher.getEmail());
            if (teacher.getCollegeId() != null) existing.setCollegeId(teacher.getCollegeId());
            if (teacher.getCollegeName() != null) existing.setCollegeName(teacher.getCollegeName());
            if (teacher.getMajorId() != null) existing.setMajorId(teacher.getMajorId());
            if (teacher.getMajorName() != null) existing.setMajorName(teacher.getMajorName());
            if (teacher.getClassIds() != null) existing.setClassIds(teacher.getClassIds());
            if (teacher.getStatus() != null) existing.setStatus(teacher.getStatus());
            if (StringUtils.hasText(teacher.getPassword())) {
                existing.setPassword(passwordUtil.encode(teacher.getPassword()));
            }
            Teacher updated = teacherRepository.save(existing);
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
        Teacher existing = teacherRepository.findById(id).orElse(null);
        if (existing == null) {
            response.put("success", false);
            response.put("message", "教师不存在");
            return ResponseEntity.status(404).body(response);
        }
        if (request.get("status") instanceof Number statusNum) {
            existing.setStatus(statusNum.intValue());
        }
        response.put("success", true);
        response.put("message", "状态更新成功");
        response.put("data", teacherRepository.save(existing));
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            teacherRepository.deleteById(id);
            response.put("success", true);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除失败：" + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }
}
