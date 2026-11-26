package com.employment.controller;

import com.employment.entity.Teacher;
import com.employment.repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/teachers")
@CrossOrigin(origins = "*")
public class TeacherController {

    @Autowired
    private TeacherRepository teacherRepository;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        Teacher teacher = teacherRepository.findByUsername(username).orElse(null);

        Map<String, Object> response = new HashMap<>();
        if (teacher != null && teacher.getPassword().equals(password)) {
            response.put("success", true);
            response.put("message", "登录成功");
            Map<String, Object> data = new HashMap<>();
            data.put("id", teacher.getId());
            data.put("username", teacher.getUsername());
            data.put("name", teacher.getName());
            data.put("department", teacher.getDepartment());
            data.put("phone", teacher.getPhone());
            data.put("email", teacher.getEmail());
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
            teacher.setId(id);
            Teacher updated = teacherRepository.save(teacher);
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
