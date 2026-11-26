package com.employment.service;

import com.employment.constants.ApplicationStatus;
import com.employment.dto.ApplicationDTO;
import com.employment.entity.*;
import com.employment.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private PositionRepository positionRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private EmploymentRecordRepository employmentRecordRepository;

    public Application apply(Application application) {
        Optional<Application> existing = applicationRepository
                .findByStudentIdAndPositionId(application.getStudentId(), application.getPositionId());
        if (existing.isPresent()) {
            throw new RuntimeException("您已投递该职位");
        }
        if (application.getStatus() == null) {
            application.setStatus(ApplicationStatus.PENDING);
        }
        return applicationRepository.save(application);
    }

    public List<ApplicationDTO> getApplicationsByStudentId(Integer studentId) {
        List<Application> applications = applicationRepository.findByStudentId(studentId);
        Map<Integer, Position> positionMap = positionRepository.findAll().stream()
                .collect(Collectors.toMap(Position::getId, p -> p));
        Map<Integer, Company> companyMap = companyRepository.findAll().stream()
                .collect(Collectors.toMap(Company::getId, c -> c));

        List<ApplicationDTO> dtoList = new ArrayList<>();
        for (Application app : applications) {
            ApplicationDTO dto = convertToDTO(app);
            Position position = positionMap.get(app.getPositionId());
            if (position != null) {
                dto.setPositionName(position.getPositionName());
                Company company = companyMap.get(position.getCompanyId());
                dto.setCompanyName(company != null ? company.getCompanyName() : null);
            }
            dtoList.add(dto);
        }
        return dtoList;
    }

    public List<ApplicationDTO> getApplicationsByCompanyId(Integer companyId) {
        List<Application> applications = applicationRepository.findByCompanyId(companyId);
        Map<Integer, Position> positionMap = positionRepository.findAll().stream()
                .collect(Collectors.toMap(Position::getId, p -> p));
        Map<Integer, Student> studentMap = studentRepository.findAll().stream()
                .collect(Collectors.toMap(Student::getId, s -> s));

        List<ApplicationDTO> dtoList = new ArrayList<>();
        for (Application app : applications) {
            ApplicationDTO dto = convertToDTO(app);
            Position position = positionMap.get(app.getPositionId());
            if (position != null) {
                dto.setPositionName(position.getPositionName());
            }
            Student student = studentMap.get(app.getStudentId());
            if (student != null) {
                dto.setStudentName(student.getName());
                dto.setStudentGender(student.getGender());
                dto.setStudentPhone(student.getPhone());
                dto.setStudentEmail(student.getEmail());
                dto.setStudentCollege(student.getCollege());
                dto.setStudentMajor(student.getMajor());
                dto.setStudentGrade(student.getGrade());
                dto.setStudentClass(student.getClassName());
            }
            dtoList.add(dto);
        }
        return dtoList;
    }

    private ApplicationDTO convertToDTO(Application application) {
        ApplicationDTO dto = new ApplicationDTO();
        dto.setId(application.getId());
        dto.setStudentId(application.getStudentId());
        dto.setPositionId(application.getPositionId());
        dto.setCompanyId(application.getCompanyId());
        dto.setStatus(application.getStatus());
        dto.setStatusName(ApplicationStatus.getStatusName(application.getStatus()));
        dto.setResume(application.getResume());
        dto.setApplyTime(application.getApplyTime());
        return dto;
    }

    public Application updateStatus(Integer id, Integer status) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("投递记录不存在"));
        application.setStatus(status);
        Application saved = applicationRepository.save(application);
        if (ApplicationStatus.HIRED.equals(status)) {
            syncEmploymentOnHire(saved);
        }
        return saved;
    }

    public Application viewApplication(Integer id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("投递记录不存在"));
        application.setStatus(ApplicationStatus.view(application.getStatus()));
        return applicationRepository.save(application);
    }

    public Application inviteInterview(Integer id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("投递记录不存在"));
        application.setStatus(ApplicationStatus.inviteInterview(application.getStatus()));
        return applicationRepository.save(application);
    }

    public Application rejectApplication(Integer id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("投递记录不存在"));
        application.setStatus(ApplicationStatus.reject(application.getStatus()));
        return applicationRepository.save(application);
    }

    public Application acceptInterview(Integer id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("投递记录不存在"));
        application.setStatus(ApplicationStatus.acceptInterview(application.getStatus()));
        return applicationRepository.save(application);
    }

    public Application rejectInterview(Integer id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("投递记录不存在"));
        application.setStatus(ApplicationStatus.rejectInterview(application.getStatus()));
        return applicationRepository.save(application);
    }

    public Application hireStudent(Integer id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("投递记录不存在"));
        application.setStatus(ApplicationStatus.hire(application.getStatus()));
        Application saved = applicationRepository.save(application);
        syncEmploymentOnHire(saved);
        return saved;
    }

    public void cancelApplication(Integer id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("投递记录不存在"));
        if (!ApplicationStatus.canStudentCancel(application.getStatus())) {
            throw new RuntimeException("当前状态不允许取消投递");
        }
        applicationRepository.deleteById(id);
    }

    private void syncEmploymentOnHire(Application application) {
        studentRepository.findById(application.getStudentId()).ifPresent(student -> {
            if (!Integer.valueOf(2).equals(student.getStatus())) {
                student.setStatus(2);
                studentRepository.save(student);
            }
            boolean hasActiveRecord = employmentRecordRepository
                    .findByStudentIdAndEmploymentStatus(student.getId(), 1)
                    .isPresent();
            if (!hasActiveRecord) {
                Position pos = positionRepository.findById(application.getPositionId()).orElse(null);
                Company company = companyRepository.findById(application.getCompanyId()).orElse(null);
                EmploymentRecord record = new EmploymentRecord();
                record.setStudentId(student.getId());
                record.setStudentName(student.getName());
                record.setCompanyId(application.getCompanyId());
                record.setCompanyName(company != null ? company.getCompanyName() : "");
                record.setPositionId(application.getPositionId());
                record.setPositionName(pos != null ? pos.getPositionName() : "");
                record.setSalary(pos != null ? pos.getSalaryMin() : null);
                record.setEmploymentStatus(1);
                record.setSignDate(LocalDateTime.now());
                record.setContractPeriod("3年");
                record.setRemarks("企业录用后自动创建就业记录");
                employmentRecordRepository.save(record);
            }
        });
    }
}
