package com.employment.controller;

import com.employment.entity.Major;
import com.employment.repository.MajorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/majors")
@CrossOrigin(origins = "*")
public class MajorController {

    @Autowired
    private MajorRepository majorRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllMajors() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Major> majors = majorRepository.findAll();
            response.put("success", true);
            response.put("message", "获取专业列表成功");
            response.put("data", majors);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取专业列表失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/college/{collegeId}")
    public ResponseEntity<Map<String, Object>> getMajorsByCollege(@PathVariable Integer collegeId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Major> majors = majorRepository.findAll().stream()
                    .filter(m -> m.getCollegeId().equals(collegeId))
                    .toList();
            response.put("success", true);
            response.put("message", "获取专业列表成功");
            response.put("data", majors);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取专业列表失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getMajorById(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Major major = majorRepository.findById(id).orElse(null);
            if (major == null) {
                response.put("success", false);
                response.put("message", "专业不存在");
                return ResponseEntity.status(404).body(response);
            }
            response.put("success", true);
            response.put("message", "获取专业成功");
            response.put("data", major);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取专业失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createMajor(@RequestBody Major major) {
        Map<String, Object> response = new HashMap<>();
        try {
            Major savedMajor = majorRepository.save(major);
            response.put("success", true);
            response.put("message", "创建专业成功");
            response.put("data", savedMajor);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建专业失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateMajor(@PathVariable Integer id, @RequestBody Major major) {
        Map<String, Object> response = new HashMap<>();
        try {
            Major existingMajor = majorRepository.findById(id).orElse(null);
            if (existingMajor == null) {
                response.put("success", false);
                response.put("message", "专业不存在");
                return ResponseEntity.status(404).body(response);
            }

            if (major.getCollegeId() != null) existingMajor.setCollegeId(major.getCollegeId());
            if (major.getName() != null) existingMajor.setName(major.getName());
            if (major.getCode() != null) existingMajor.setCode(major.getCode());
            if (major.getDescription() != null) existingMajor.setDescription(major.getDescription());
            if (major.getDegree() != null) existingMajor.setDegree(major.getDegree());
            if (major.getDuration() != null) existingMajor.setDuration(major.getDuration());
            if (major.getStatus() != null) existingMajor.setStatus(major.getStatus());
            Major updatedMajor = majorRepository.save(existingMajor);
            response.put("success", true);
            response.put("message", "更新专业成功");
            response.put("data", updatedMajor);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新专业失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteMajor(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!majorRepository.existsById(id)) {
                response.put("success", false);
                response.put("message", "专业不存在");
                return ResponseEntity.status(404).body(response);
            }

            majorRepository.deleteById(id);
            response.put("success", true);
            response.put("message", "删除专业成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除专业失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
