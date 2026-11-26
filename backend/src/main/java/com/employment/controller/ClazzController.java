package com.employment.controller;

import com.employment.entity.Clazz;
import com.employment.repository.ClazzRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/classes")
@CrossOrigin(origins = "*")
public class ClazzController {

    @Autowired
    private ClazzRepository clazzRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllClasses() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Clazz> classes = clazzRepository.findAll();
            response.put("success", true);
            response.put("message", "获取班级列表成功");
            response.put("data", classes);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取班级列表失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/major/{majorId}")
    public ResponseEntity<Map<String, Object>> getClassesByMajor(@PathVariable Integer majorId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Clazz> classes = clazzRepository.findAll().stream()
                    .filter(c -> c.getMajorId().equals(majorId))
                    .toList();
            response.put("success", true);
            response.put("message", "获取班级列表成功");
            response.put("data", classes);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取班级列表失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getClazzById(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Clazz clazz = clazzRepository.findById(id).orElse(null);
            if (clazz == null) {
                response.put("success", false);
                response.put("message", "班级不存在");
                return ResponseEntity.status(404).body(response);
            }
            response.put("success", true);
            response.put("message", "获取班级成功");
            response.put("data", clazz);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取班级失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createClazz(@RequestBody Clazz clazz) {
        Map<String, Object> response = new HashMap<>();
        try {
            Clazz savedClazz = clazzRepository.save(clazz);
            response.put("success", true);
            response.put("message", "创建班级成功");
            response.put("data", savedClazz);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建班级失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateClazz(@PathVariable Integer id, @RequestBody Clazz clazz) {
        Map<String, Object> response = new HashMap<>();
        try {
            Clazz existingClazz = clazzRepository.findById(id).orElse(null);
            if (existingClazz == null) {
                response.put("success", false);
                response.put("message", "班级不存在");
                return ResponseEntity.status(404).body(response);
            }

            clazz.setId(id);
            Clazz updatedClazz = clazzRepository.save(clazz);
            response.put("success", true);
            response.put("message", "更新班级成功");
            response.put("data", updatedClazz);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新班级失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteClazz(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!clazzRepository.existsById(id)) {
                response.put("success", false);
                response.put("message", "班级不存在");
                return ResponseEntity.status(404).body(response);
            }

            clazzRepository.deleteById(id);
            response.put("success", true);
            response.put("message", "删除班级成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除班级失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
