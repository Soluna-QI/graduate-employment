package com.employment.controller;

import com.employment.entity.EmploymentRecord;
import com.employment.repository.EmploymentRecordRepository;
import com.employment.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employment-records")
@CrossOrigin(origins = "*")
public class EmploymentRecordController {

    @Autowired
    private EmploymentRecordRepository employmentRecordRepository;

    @Autowired
    private StudentRepository studentRepository;

    @GetMapping("/student/{studentId}")
    public ResponseEntity<Map<String, Object>> getByStudent(@PathVariable Integer studentId) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", employmentRecordRepository.findByStudentIdOrderByCreateTimeDesc(studentId));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<Map<String, Object>> getByCompany(@PathVariable Integer companyId) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", employmentRecordRepository.findByCompanyIdOrderByCreateTimeDesc(companyId));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<Map<String, Object>> getByTeacher(@PathVariable Integer teacherId) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", employmentRecordRepository.findByTeacherIdOrderByCreateTimeDesc(teacherId));
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody EmploymentRecord record) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (record.getSignDate() == null) {
                record.setSignDate(LocalDateTime.now());
            }
            if (record.getEmploymentStatus() == null) {
                record.setEmploymentStatus(1);
            }
            EmploymentRecord saved = employmentRecordRepository.save(record);
            if (saved.getStudentId() != null) {
                studentRepository.findById(saved.getStudentId()).ifPresent(student -> {
                    student.setStatus(2);
                    studentRepository.save(student);
                });
            }
            response.put("success", true);
            response.put("message", "记录成功");
            response.put("data", saved);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "记录失败：" + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(@PathVariable Integer id, @RequestBody EmploymentRecord record) {
        Map<String, Object> response = new HashMap<>();
        try {
            record.setId(id);
            EmploymentRecord updated = employmentRecordRepository.save(record);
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
            employmentRecordRepository.deleteById(id);
            response.put("success", true);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除失败：" + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }
}
