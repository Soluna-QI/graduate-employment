package com.employment.controller;

import com.employment.entity.College;
import com.employment.repository.CollegeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/colleges")
@CrossOrigin(origins = "*")
public class CollegeController {

    @Autowired
    private CollegeRepository collegeRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllColleges() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<College> colleges = collegeRepository.findAll();
            response.put("success", true);
            response.put("message", "获取学院列表成功");
            response.put("data", colleges);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取学院列表失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getCollegeById(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            College college = collegeRepository.findById(id).orElse(null);
            if (college == null) {
                response.put("success", false);
                response.put("message", "学院不存在");
                return ResponseEntity.status(404).body(response);
            }
            response.put("success", true);
            response.put("message", "获取学院成功");
            response.put("data", college);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取学院失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createCollege(@RequestBody College college) {
        Map<String, Object> response = new HashMap<>();
        try {
            College savedCollege = collegeRepository.save(college);
            response.put("success", true);
            response.put("message", "创建学院成功");
            response.put("data", savedCollege);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建学院失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateCollege(@PathVariable Integer id, @RequestBody College college) {
        Map<String, Object> response = new HashMap<>();
        try {
            College existingCollege = collegeRepository.findById(id).orElse(null);
            if (existingCollege == null) {
                response.put("success", false);
                response.put("message", "学院不存在");
                return ResponseEntity.status(404).body(response);
            }

            if (college.getName() != null) existingCollege.setName(college.getName());
            if (college.getCode() != null) existingCollege.setCode(college.getCode());
            if (college.getDescription() != null) existingCollege.setDescription(college.getDescription());
            if (college.getDean() != null) existingCollege.setDean(college.getDean());
            if (college.getPhone() != null) existingCollege.setPhone(college.getPhone());
            if (college.getStatus() != null) existingCollege.setStatus(college.getStatus());
            College updatedCollege = collegeRepository.save(existingCollege);
            response.put("success", true);
            response.put("message", "更新学院成功");
            response.put("data", updatedCollege);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新学院失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteCollege(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!collegeRepository.existsById(id)) {
                response.put("success", false);
                response.put("message", "学院不存在");
                return ResponseEntity.status(404).body(response);
            }

            collegeRepository.deleteById(id);
            response.put("success", true);
            response.put("message", "删除学院成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除学院失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
