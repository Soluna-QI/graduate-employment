package com.employment.controller;

import com.employment.constants.ApplicationStatus;
import com.employment.entity.*;
import com.employment.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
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

    private Set<Integer> resolveEmployedStudentIds(List<Student> students, List<EmploymentRecord> records) {
        Set<Integer> ids = records.stream()
                .filter(r -> r.getStudentId() != null && (r.getEmploymentStatus() == null || r.getEmploymentStatus() != 3))
                .map(EmploymentRecord::getStudentId)
                .collect(Collectors.toSet());
        students.stream()
                .filter(s -> s.getId() != null && Integer.valueOf(2).equals(s.getStatus()))
                .map(Student::getId)
                .forEach(ids::add);
        return ids;
    }

    private String formatRate(long numerator, long denominator) {
        if (denominator <= 0) return "0.00";
        return String.format("%.2f", (double) numerator / denominator * 100);
    }

    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> getOverview() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Student> students = studentRepository.findAll();
            List<EmploymentRecord> records = employmentRecordRepository.findAll();
            List<Application> applications = applicationRepository.findAll();

            long employedCount = resolveEmployedStudentIds(students, records).size();
            long pendingApps = applications.stream()
                    .filter(a -> ApplicationStatus.PENDING.equals(a.getStatus()))
                    .count();
            long acceptedApps = applications.stream()
                    .filter(a -> ApplicationStatus.HIRED.equals(a.getStatus()))
                    .count();

            Map<String, Object> data = new HashMap<>();
            data.put("studentCount", (long) students.size());
            data.put("companyCount", companyRepository.count());
            data.put("positionCount", positionRepository.count());
            data.put("applicationCount", (long) applications.size());
            data.put("employedCount", employedCount);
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

    @GetMapping("/employment-rate")
    public ResponseEntity<Map<String, Object>> getEmploymentRate() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Student> allStudents = studentRepository.findAll();
            List<EmploymentRecord> records = employmentRecordRepository.findAll();
            long totalStudents = allStudents.size();
            long employedStudents = Math.min(totalStudents, resolveEmployedStudentIds(allStudents, records).size());
            String formattedRate = formatRate(employedStudents, totalStudents);

            Map<String, Object> data = new HashMap<>();
            data.put("total", totalStudents);
            data.put("employed", employedStudents);
            data.put("unemployed", Math.max(0L, totalStudents - employedStudents));
            data.put("rate", formattedRate);
            data.put("employmentRate", formattedRate);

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

    @GetMapping("/college-employment")
    public ResponseEntity<Map<String, Object>> getCollegeEmployment() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<College> colleges = collegeRepository.findAll();
            List<Student> allStudents = studentRepository.findAll();
            List<EmploymentRecord> records = employmentRecordRepository.findAll();
            Set<Integer> employedIds = resolveEmployedStudentIds(allStudents, records);

            List<Map<String, Object>> data = new ArrayList<>();
            for (College college : colleges) {
                List<Student> collegeStudents = allStudents.stream()
                        .filter(s -> (college.getName() != null && college.getName().equals(s.getCollege()))
                                || (college.getId() != null && college.getId().equals(s.getCollegeId())))
                        .collect(Collectors.toList());

                long totalStudents = collegeStudents.size();
                long employedCount = collegeStudents.stream()
                        .filter(s -> employedIds.contains(s.getId()))
                        .count();

                Map<String, Object> item = new HashMap<>();
                item.put("name", college.getName());
                item.put("total", totalStudents);
                item.put("employed", employedCount);
                item.put("rate", formatRate(employedCount, totalStudents));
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

    @GetMapping("/major-employment")
    public ResponseEntity<Map<String, Object>> getMajorEmployment() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Student> allStudents = studentRepository.findAll();
            List<EmploymentRecord> records = employmentRecordRepository.findAll();
            Set<Integer> employedIds = resolveEmployedStudentIds(allStudents, records);

            Map<String, List<Student>> majorStudentsMap = allStudents.stream()
                    .filter(s -> s.getMajor() != null && !s.getMajor().isBlank())
                    .collect(Collectors.groupingBy(Student::getMajor));

            List<Map<String, Object>> data = new ArrayList<>();
            for (Map.Entry<String, List<Student>> entry : majorStudentsMap.entrySet()) {
                List<Student> students = entry.getValue();
                long totalStudents = students.size();
                long employedCount = students.stream()
                        .filter(s -> employedIds.contains(s.getId()))
                        .count();

                Map<String, Object> item = new HashMap<>();
                item.put("name", entry.getKey());
                item.put("total", totalStudents);
                item.put("employed", employedCount);
                item.put("rate", formatRate(employedCount, totalStudents));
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

    @GetMapping("/position-distribution")
    public ResponseEntity<Map<String, Object>> getPositionDistribution() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Position> positions = positionRepository.findAll();
            Map<String, Long> positionTypeMap = positions.stream()
                    .filter(p -> p.getJobType() != null)
                    .collect(Collectors.groupingBy(Position::getJobType, LinkedHashMap::new, Collectors.counting()));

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

    @GetMapping("/salary-distribution")
    public ResponseEntity<Map<String, Object>> getSalaryDistribution() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Position> positions = positionRepository.findAll();
            Map<String, Long> salaryMap = new LinkedHashMap<>();
            salaryMap.put("5k以下", 0L);
            salaryMap.put("5k-10k", 0L);
            salaryMap.put("10k-15k", 0L);
            salaryMap.put("15k-20k", 0L);
            salaryMap.put("20k以上", 0L);

            for (Position pos : positions) {
                if (pos.getSalaryMin() != null && pos.getSalaryMax() != null) {
                    int avgSalary = pos.getSalaryMin().add(pos.getSalaryMax())
                            .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP)
                            .intValue();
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

    @GetMapping("/monthly-trend")
    public ResponseEntity<Map<String, Object>> getMonthlyTrend() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<EmploymentRecord> records = employmentRecordRepository.findAll();
            Map<String, Long> monthlyMap = new LinkedHashMap<>();
            for (int m = 1; m <= 12; m++) {
                monthlyMap.put(m + "月", 0L);
            }

            for (EmploymentRecord record : records) {
                if (record.getSignDate() != null) {
                    String monthKey = record.getSignDate().getMonthValue() + "月";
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
