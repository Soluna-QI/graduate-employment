package com.employment.controller;

import com.employment.entity.Post;
import com.employment.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
@CrossOrigin(origins = "*")
public class PostController {

    @Autowired
    private PostRepository postRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll(@RequestParam(required = false) Integer userId,
                                                       @RequestParam(required = false) String userType) {
        Map<String, Object> response = new HashMap<>();
        List<Post> list;
        if (userId != null && userType != null) {
            list = postRepository.findByUserIdAndUserTypeOrderByCreateTimeDesc(userId, userType);
        } else if (userType != null) {
            list = postRepository.findByPostTypeAndStatusOrderByCreateTimeDesc(userType, 1);
        } else {
            list = postRepository.findAll();
        }
        response.put("success", true);
        response.put("data", list);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        Post post = postRepository.findById(id).orElse(null);
        if (post != null) {
            post.setViewCount(post.getViewCount() + 1);
            postRepository.save(post);
            response.put("success", true);
            response.put("data", post);
        } else {
            response.put("success", false);
            response.put("message", "内容不存在");
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody Post post) {
        Map<String, Object> response = new HashMap<>();
        try {
            Post saved = postRepository.save(post);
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
    public ResponseEntity<Map<String, Object>> update(@PathVariable Integer id, @RequestBody Post post) {
        Map<String, Object> response = new HashMap<>();
        try {
            Post existing = postRepository.findById(id).orElse(null);
            if (existing == null) {
                response.put("success", false);
                response.put("message", "内容不存在");
                return ResponseEntity.status(404).body(response);
            }
            if (post.getTitle() != null) existing.setTitle(post.getTitle());
            if (post.getContent() != null) existing.setContent(post.getContent());
            if (post.getPostType() != null) existing.setPostType(post.getPostType());
            if (post.getCoverImage() != null) existing.setCoverImage(post.getCoverImage());
            if (post.getStatus() != null) existing.setStatus(post.getStatus());
            Post updated = postRepository.save(existing);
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
            postRepository.deleteById(id);
            response.put("success", true);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除失败：" + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }
}
