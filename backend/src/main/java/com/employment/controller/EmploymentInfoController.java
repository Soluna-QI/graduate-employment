package com.employment.controller;

import com.employment.entity.EmploymentInfo;
import com.employment.repository.EmploymentInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employment-info")
@CrossOrigin(origins = "*")
public class EmploymentInfoController {

    @Autowired
    private EmploymentInfoRepository employmentInfoRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll(@RequestParam(required = false) String infoType) {
        Map<String, Object> response = new HashMap<>();
        List<EmploymentInfo> list;
        if (infoType != null && !infoType.isEmpty()) {
            list = employmentInfoRepository.findByInfoTypeAndStatusOrderByCreateTimeDesc(infoType, 1);
        } else {
            list = employmentInfoRepository.findByStatusOrderByCreateTimeDesc(1);
        }
        response.put("success", true);
        response.put("data", list);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        EmploymentInfo info = employmentInfoRepository.findById(id).orElse(null);
        if (info != null) {
            info.setViewCount(info.getViewCount() + 1);
            employmentInfoRepository.save(info);
            response.put("success", true);
            response.put("data", info);
        } else {
            response.put("success", false);
            response.put("message", "信息不存在");
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody EmploymentInfo info) {
        Map<String, Object> response = new HashMap<>();
        try {
            EmploymentInfo saved = employmentInfoRepository.save(info);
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
    public ResponseEntity<Map<String, Object>> update(@PathVariable Integer id, @RequestBody EmploymentInfo info) {
        Map<String, Object> response = new HashMap<>();
        try {
            EmploymentInfo existing = employmentInfoRepository.findById(id).orElse(null);
            if (existing == null) {
                response.put("success", false);
                response.put("message", "信息不存在");
                return ResponseEntity.status(404).body(response);
            }
            if (info.getTitle() != null) existing.setTitle(info.getTitle());
            if (info.getInfoType() != null) existing.setInfoType(info.getInfoType());
            if (info.getContent() != null) existing.setContent(info.getContent());
            if (info.getCoverImage() != null) existing.setCoverImage(info.getCoverImage());
            if (info.getStatus() != null) existing.setStatus(info.getStatus());
            EmploymentInfo updated = employmentInfoRepository.save(existing);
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
            employmentInfoRepository.deleteById(id);
            response.put("success", true);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除失败：" + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }
}
