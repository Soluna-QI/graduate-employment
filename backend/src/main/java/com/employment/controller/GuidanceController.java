package com.employment.controller;

import com.employment.entity.Guidance;
import com.employment.repository.GuidanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/guidance")
@CrossOrigin(origins = "*")
public class GuidanceController {

    @Autowired
    private GuidanceRepository guidanceRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll(@RequestParam(required = false) String category) {
        Map<String, Object> response = new HashMap<>();
        List<Guidance> list;
        if (category != null && !category.isEmpty()) {
            list = guidanceRepository.findByCategoryAndStatusOrderByCreateTimeDesc(category, 1);
        } else {
            list = guidanceRepository.findByStatusOrderByCreateTimeDesc(1);
        }
        response.put("success", true);
        response.put("data", list);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        Guidance guidance = guidanceRepository.findById(id).orElse(null);
        if (guidance != null) {
            guidance.setViewCount(guidance.getViewCount() + 1);
            guidanceRepository.save(guidance);
            response.put("success", true);
            response.put("data", guidance);
        } else {
            response.put("success", false);
            response.put("message", "指导文章不存在");
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<Map<String, Object>> getByTeacher(@PathVariable Integer teacherId) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", guidanceRepository.findByTeacherIdAndStatusOrderByCreateTimeDesc(teacherId, 1));
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody Guidance guidance) {
        Map<String, Object> response = new HashMap<>();
        try {
            Guidance saved = guidanceRepository.save(guidance);
            response.put("success", true);
            response.put("message", "发布成功");
            response.put("data", saved);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "发布失败：" + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(@PathVariable Integer id, @RequestBody Guidance guidance) {
        Map<String, Object> response = new HashMap<>();
        try {
            Guidance existing = guidanceRepository.findById(id).orElse(null);
            if (existing == null) {
                response.put("success", false);
                response.put("message", "指导文章不存在");
                return ResponseEntity.status(404).body(response);
            }
            if (guidance.getTitle() != null) existing.setTitle(guidance.getTitle());
            if (guidance.getCategory() != null) existing.setCategory(guidance.getCategory());
            if (guidance.getContent() != null) existing.setContent(guidance.getContent());
            if (guidance.getCoverImage() != null) existing.setCoverImage(guidance.getCoverImage());
            if (guidance.getStatus() != null) existing.setStatus(guidance.getStatus());
            Guidance updated = guidanceRepository.save(existing);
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
            guidanceRepository.deleteById(id);
            response.put("success", true);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除失败：" + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }
}
