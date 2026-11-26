package com.employment.controller;

import com.employment.entity.Announcement;
import com.employment.repository.AnnouncementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/announcements")
@CrossOrigin(origins = "*")
public class AnnouncementController {

    @Autowired
    private AnnouncementRepository announcementRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll(@RequestParam(required = false) String category) {
        Map<String, Object> response = new HashMap<>();
        List<Announcement> list;
        if (category != null && !category.isEmpty()) {
            list = announcementRepository.findByCategoryAndStatusOrderByCreateTimeDesc(category, 1);
        } else {
            list = announcementRepository.findByStatusOrderByCreateTimeDesc(1);
        }
        response.put("success", true);
        response.put("data", list);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        Announcement announcement = announcementRepository.findById(id).orElse(null);
        if (announcement != null) {
            announcement.setViewCount(announcement.getViewCount() + 1);
            announcementRepository.save(announcement);
            response.put("success", true);
            response.put("data", announcement);
        } else {
            response.put("success", false);
            response.put("message", "公告不存在");
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody Announcement announcement) {
        Map<String, Object> response = new HashMap<>();
        try {
            Announcement saved = announcementRepository.save(announcement);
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
    public ResponseEntity<Map<String, Object>> update(@PathVariable Integer id, @RequestBody Announcement announcement) {
        Map<String, Object> response = new HashMap<>();
        try {
            Announcement existing = announcementRepository.findById(id).orElse(null);
            if (existing == null) {
                response.put("success", false);
                response.put("message", "公告不存在");
                return ResponseEntity.status(404).body(response);
            }
            if (announcement.getTitle() != null) existing.setTitle(announcement.getTitle());
            if (announcement.getCategory() != null) existing.setCategory(announcement.getCategory());
            if (announcement.getContent() != null) existing.setContent(announcement.getContent());
            if (announcement.getIsTop() != null) existing.setIsTop(announcement.getIsTop());
            if (announcement.getStatus() != null) existing.setStatus(announcement.getStatus());
            Announcement updated = announcementRepository.save(existing);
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
            announcementRepository.deleteById(id);
            response.put("success", true);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除失败：" + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }
}
