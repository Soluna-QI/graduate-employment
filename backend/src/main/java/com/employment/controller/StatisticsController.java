package com.employment.controller;

import com.employment.entity.*;
import com.employment.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin(origins = "*")
public class StatisticsController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private PositionRepository positionRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private EmploymentRecordRepository employmentRecordRepository;

    @Autowired
    private CollegeRepository collegeRepository;

    @Autowired
    private MajorRepository majorRepository;

    @Autowired
    private ClazzRepository clazzRepository;

    // 获取总体统计数据
    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> getOverview() {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("studentCount", studentRepository.count());
            data.put("companyCount", companyRepository.count());
            data.put("positionCount", positionRepository.count());
            data.put("applicationCount", applicationRepository.count());
            data.put("employedCount", employmentRecordRepository.count());

            long pendingApps = applicationRepository.findAll().stream()
                    .filter(a -> a.getStatus().equals("PENDING")).count();
            long acceptedApps = applicationRepository.findAll().stream()
                    .filter(a -> a.getStatus().equals("HIRED")).count();
            data.put("pendingApplications", pendingApps);
            data.put("acceptedApplications", acceptedApps);

            response.put("success", true);
            response.put("message", "获取统计数据成功");
            response.put("data", data);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取统计数据失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    // 获取就业率统计
    @GetMapping("/employment-rate")
    public ResponseEntity<Map<String, Object>> getEmploymentRate() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Student> allStudents = studentRepository.findAll();
            long totalStudents = allStudents.size();
            long employedStudents = employmentRecordRepository.count();

            Map<String, Object> data = new HashMap<>();
            data.put("total", totalStudents);
            data.put("employed", employedStudents);
            data.put("unemployed", totalStudents - employedStudents);
            data.put("employmentRate", totalStudents > 0 ?
                    String.format("%.2f", (double) employedStudents / totalStudents * 100) : "0.00");

            response.put("success", true);
            response.put("message", "获取就业率统计成功");
            response.put("data", data);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取就业率统计失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    // 获取学院就业率对比
    @GetMapping("/college-employment")
    public ResponseEntity<Map<String, Object>> getCollegeEmployment() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<College> colleges = collegeRepository.findAll();
            List<Map<String, Object>> data = new ArrayList<>();

            for (College college : colleges) {
                List<Student> collegeStudents = studentRepository.findAll().stream()
                        .filter(s -> college.getName().equals(s.getCollege()))
                        .collect(Collectors.toList());

                long totalStudents = collegeStudents.size();
                long employedCount = 0;

                if (totalStudents > 0) {
                    for (Student student : collegeStudents) {
                        boolean isEmployed = employmentRecordRepository.findAll().stream()
                                .anyMatch(er -> er.getStudentId().equals(student.getStudentId()));
                        if (isEmployed) employedCount++;
                    }
                }

                Map<String, Object> item = new HashMap<>();
                item.put("name", college.getName());
                item.put("total", totalStudents);
                item.put("employed", employedCount);
                item.put("rate", totalStudents > 0 ?
                        String.format("%.2f", (double) employedCount / totalStudents * 100) : "0.00");
                data.add(item);
            }

            response.put("success", true);
            response.put("message", "获取学院就业率成功");
            response.put("data", data);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取学院就业率失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    // 获取专业就业率对比
    @GetMapping("/major-employment")
    public ResponseEntity<Map<String, Object>> getMajorEmployment() {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, List<Student>> majorStudentsMap = studentRepository.findAll().stream()
                    .filter(s -> s.getMajor() != null)
                    .collect(Collectors.groupingBy(Student::getMajor));

            List<Map<String, Object>> data = new ArrayList<>();

            for (Map.Entry<String, List<Student>> entry : majorStudentsMap.entrySet()) {
                String major = entry.getKey();
                List<Student> students = entry.getValue();
                long totalStudents = students.size();
                long employedCount = 0;

                for (Student student : students) {
                    boolean isEmployed = employmentRecordRepository.findAll().stream()
                            .anyMatch(er -> er.getStudentId().equals(student.getStudentId()));
                    if (isEmployed) employedCount++;
                }

                Map<String, Object> item = new HashMap<>();
                item.put("name", major);
                item.put("total", totalStudents);
                item.put("employed", employedCount);
                item.put("rate", totalStudents > 0 ?
                        String.format("%.2f", (double) employedCount / totalStudents * 100) : "0.00");
                data.add(item);
            }

            data.sort((a, b) -> Double.compare(
                    Double.parseDouble((String) b.get("rate")),
                    Double.parseDouble((String) a.get("rate"))));

            response.put("success", true);
            response.put("message", "获取专业就业率成功");
            response.put("data", data);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取专业就业率失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    // 获取职位分布统计
    @GetMapping("/position-distribution")
    public ResponseEntity<Map<String, Object>> getPositionDistribution() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Position> positions = positionRepository.findAll();
            Map<String, Long> positionTypeMap = positions.stream()
                    .filter(p -> p.getJobType() != null)
                    .collect(Collectors.groupingBy(Position::getJobType, Collectors.counting()));

            List<Map<String, Object>> data = new ArrayList<>();
            for (Map.Entry<String, Long> entry : positionTypeMap.entrySet()) {
                Map<String, Object> item = new HashMap<>();
                item.put("name", entry.getKey());
                item.put("value", entry.getValue());
                data.add(item);
            }

            response.put("success", true);
            response.put("message", "获取职位分布成功");
            response.put("data", data);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取职位分布失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    // 获取薪资范围统计
    @GetMapping("/salary-distribution")
    public ResponseEntity<Map<String, Object>> getSalaryDistribution() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Position> positions = positionRepository.findAll();
            Map<String, Long> salaryMap = new HashMap<>();
            salaryMap.put("5k以下", 0L);
            salaryMap.put("5k-10k", 0L);
            salaryMap.put("10k-15k", 0L);
            salaryMap.put("15k-20k", 0L);
            salaryMap.put("20k以上", 0L);

            for (Position pos : positions) {
                if (pos.getSalaryMin() != null && pos.getSalaryMax() != null) {
                    int avgSalary = pos.getSalaryMin().add(pos.getSalaryMax()).divide(BigDecimal.valueOf(2)).intValue();
                    if (avgSalary < 5000) {
                        salaryMap.put("5k以下", salaryMap.get("5k以下") + 1);
                    } else if (avgSalary < 10000) {
                        salaryMap.put("5k-10k", salaryMap.get("5k-10k") + 1);
                    } else if (avgSalary < 15000) {
                        salaryMap.put("10k-15k", salaryMap.get("10k-15k") + 1);
                    } else if (avgSalary < 20000) {
                        salaryMap.put("15k-20k", salaryMap.get("15k-20k") + 1);
                    } else {
                        salaryMap.put("20k以上", salaryMap.get("20k以上") + 1);
                    }
                }
            }

            List<Map<String, Object>> data = new ArrayList<>();
            for (Map.Entry<String, Long> entry : salaryMap.entrySet()) {
                Map<String, Object> item = new HashMap<>();
                item.put("name", entry.getKey());
                item.put("value", entry.getValue());
                data.add(item);
            }

            response.put("success", true);
            response.put("message", "获取薪资分布成功");
            response.put("data", data);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取薪资分布失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    // 获取月度就业趋势
    @GetMapping("/monthly-trend")
    public ResponseEntity<Map<String, Object>> getMonthlyTrend() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<EmploymentRecord> records = employmentRecordRepository.findAll();
            Map<String, Long> monthlyMap = new LinkedHashMap<>();
            monthlyMap.put("1月", 0L);
            monthlyMap.put("2月", 0L);
            monthlyMap.put("3月", 0L);
            monthlyMap.put("4月", 0L);
            monthlyMap.put("5月", 0L);
            monthlyMap.put("6月", 0L);
            monthlyMap.put("7月", 0L);
            monthlyMap.put("8月", 0L);
            monthlyMap.put("9月", 0L);
            monthlyMap.put("10月", 0L);
            monthlyMap.put("11月", 0L);
            monthlyMap.put("12月", 0L);

            for (EmploymentRecord record : records) {
                if (record.getSignDate() != null) {
                    int month = record.getSignDate().getMonthValue();
                    String monthKey = month + "月";
                    if (monthlyMap.containsKey(monthKey)) {
                        monthlyMap.put(monthKey, monthlyMap.get(monthKey) + 1);
                    }
                }
            }

            List<Map<String, Object>> data = new ArrayList<>();
            for (Map.Entry<String, Long> entry : monthlyMap.entrySet()) {
                Map<String, Object> item = new HashMap<>();
                item.put("month", entry.getKey());
                item.put("count", entry.getValue());
                data.add(item);
            }

            response.put("success", true);
            response.put("message", "获取月度趋势成功");
            response.put("data", data);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取月度趋势失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
