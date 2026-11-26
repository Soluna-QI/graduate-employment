package com.employment.controller;

import com.employment.entity.Message;
import com.employment.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "*")
public class MessageController {

    @Autowired
    private MessageRepository messageRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", messageRepository.findAllByOrderByCreateTimeDesc());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my")
    public ResponseEntity<Map<String, Object>> getMyMessages(
            @RequestParam Integer userId,
            @RequestParam(required = false) String userType) {
        Map<String, Object> response = new HashMap<>();
        List<Message> list = messageRepository.findByUserIdOrderByCreateTimeDesc(userId).stream()
                .filter(m -> !StringUtils.hasText(userType) || userType.equals(m.getUserType()))
                .toList();
        response.put("success", true);
        response.put("data", list);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody Message message) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!StringUtils.hasText(message.getName())) {
                message.setName("匿名用户");
            }
            if (!StringUtils.hasText(message.getEmail())) {
                message.setEmail("user@campus.local");
            }
            if (!StringUtils.hasText(message.getSubject())) {
                message.setSubject("咨询留言");
            }
            if (!StringUtils.hasText(message.getType())) {
                message.setType("就业问题");
            }
            Message saved = messageRepository.save(message);
            response.put("success", true);
            response.put("message", "提交成功");
            response.put("data", saved);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "提交失败：" + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/reply")
    public ResponseEntity<Map<String, Object>> reply(@PathVariable Integer id, @RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Message message = messageRepository.findById(id).orElse(null);
            if (message != null) {
                message.setReply(request.get("reply"));
                message.setReplyTime(LocalDateTime.now());
                message.setReplyBy(StringUtils.hasText(request.get("reply_by")) ? request.get("reply_by") : "指导教师");
                message.setIsReplied(1);
                messageRepository.save(message);
                response.put("success", true);
                response.put("message", "回复成功");
                response.put("data", message);
            } else {
                response.put("success", false);
                response.put("message", "留言不存在");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "回复失败：" + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            messageRepository.deleteById(id);
            response.put("success", true);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除失败：" + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }
}
