package com.employment.controller;

import com.employment.entity.StudentGuidance;
import com.employment.repository.StudentGuidanceRepository;
import com.employment.repository.StudentRepository;
import com.employment.entity.Student;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/student-guidance")
@CrossOrigin(origins = "*")
public class StudentGuidanceController {

    @Autowired
    private StudentGuidanceRepository guidanceRepository;

    @Autowired
    private StudentRepository studentRepository;

    @GetMapping
    public ResponseEntity<?> getAll() {
        try {
            List<StudentGuidance> list = guidanceRepository.findAll();
            return ResponseEntity.ok(Map.of("success", true, "data", list));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<?> getByTeacherId(@PathVariable Integer teacherId) {
        try {
            List<StudentGuidance> list = guidanceRepository.findByTeacherIdOrderByCreateTime(teacherId);
            return ResponseEntity.ok(Map.of("success", true, "data", list));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<?> getByStudentId(@PathVariable Integer studentId) {
        try {
            List<StudentGuidance> list = guidanceRepository.findByStudentId(studentId);
            return ResponseEntity.ok(Map.of("success", true, "data", list));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody StudentGuidance guidance) {
        try {
            guidanceRepository.save(guidance);
            return ResponseEntity.ok(Map.of("success", true, "message", "添加指导记录成功", "data", guidance));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody StudentGuidance guidance) {
        try {
            StudentGuidance existing = guidanceRepository.findById(id).orElse(null);
            if (existing == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "记录不存在"));
            }
            if (guidance.getContent() != null) existing.setContent(guidance.getContent());
            if (guidance.getGuidanceType() != null) existing.setGuidanceType(guidance.getGuidanceType());
            if (guidance.getFollowUpStatus() != null) existing.setFollowUpStatus(guidance.getFollowUpStatus());
            if (guidance.getNextFollowTime() != null) existing.setNextFollowTime(guidance.getNextFollowTime());
            guidanceRepository.save(existing);
            return ResponseEntity.ok(Map.of("success", true, "message", "更新成功", "data", existing));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        try {
            guidanceRepository.deleteById(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "删除成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/batch")
    public ResponseEntity<?> batchCreate(@RequestBody Map<String, Object> request) {
        try {
            List<Integer> studentIds = (List<Integer>) request.get("studentIds");
            Integer teacherId = (Integer) request.get("teacherId");
            String teacherName = (String) request.get("teacherName");
            String guidanceType = (String) request.get("guidanceType");
            String content = (String) request.get("content");

            List<StudentGuidance> createdList = new ArrayList<>();
            for (Integer studentId : studentIds) {
                Student student = studentRepository.findById(studentId).orElse(null);
                if (student != null) {
                    StudentGuidance guidance = new StudentGuidance();
                    guidance.setStudentId(studentId);
                    guidance.setStudentName(student.getName());
                    guidance.setTeacherId(teacherId);
                    guidance.setTeacherName(teacherName);
                    guidance.setGuidanceType(guidanceType);
                    guidance.setContent(content);
                    guidanceRepository.save(guidance);
                    createdList.add(guidance);
                }
            }
            return ResponseEntity.ok(Map.of("success", true, "message", "批量添加成功", "data", createdList));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
