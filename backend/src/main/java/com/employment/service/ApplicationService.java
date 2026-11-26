package com.employment.service;

import com.employment.constants.ApplicationStatus;
import com.employment.dto.ApplicationDTO;
import com.employment.entity.Application;
import com.employment.entity.Company;
import com.employment.entity.Position;
import com.employment.entity.Student;
import com.employment.repository.ApplicationRepository;
import com.employment.repository.CompanyRepository;
import com.employment.repository.PositionRepository;
import com.employment.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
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

    // 投递简历
    public Application apply(Application application) {
        // 检查是否已投递
        Optional<Application> existing = applicationRepository
                .findByStudentIdAndPositionId(application.getStudentId(), application.getPositionId());
        if (existing.isPresent()) {
            throw new RuntimeException("您已投递该职位");
        }
        return applicationRepository.save(application);
    }

    // 获取学生的投递记录（包含职位和公司名称）
    public List<ApplicationDTO> getApplicationsByStudentId(Integer studentId) {
        List<Application> applications = applicationRepository.findByStudentId(studentId);

        // 获取所有职位和公司
        List<Position> positions = positionRepository.findAll();
        List<Company> companies = companyRepository.findAll();

        // 创建映射
        Map<Integer, Position> positionMap = positions.stream()
                .collect(Collectors.toMap(Position::getId, p -> p));
        Map<Integer, Company> companyMap = companies.stream()
                .collect(Collectors.toMap(Company::getId, c -> c));

        // 转换为DTO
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

    // 获取企业的投递记录（包含学生信息）
    public List<ApplicationDTO> getApplicationsByCompanyId(Integer companyId) {
        List<Application> applications = applicationRepository.findByCompanyId(companyId);

        // 获取所有职位和学生
        List<Position> positions = positionRepository.findAll();
        List<Student> students = studentRepository.findAll();

        // 创建映射
        Map<Integer, Position> positionMap = positions.stream()
                .collect(Collectors.toMap(Position::getId, p -> p));
        Map<Integer, Student> studentMap = students.stream()
                .collect(Collectors.toMap(Student::getId, s -> s));

        // 转换为DTO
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

    // 转换Application到ApplicationDTO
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

    // 更新投递状态（已废弃，请使用具体的业务方法）
    public Application updateStatus(Integer id, Integer status) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("投递记录不存在"));
        application.setStatus(status);
        return applicationRepository.save(application);
    }

    // ========== 以下是带状态流转验证的业务方法 ==========

    // 企业查看简历
    public Application viewApplication(Integer id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("投递记录不存在"));
        Integer newStatus = ApplicationStatus.view(application.getStatus());
        application.setStatus(newStatus);
        return applicationRepository.save(application);
    }

    // 企业邀请面试
    public Application inviteInterview(Integer id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("投递记录不存在"));
        Integer newStatus = ApplicationStatus.inviteInterview(application.getStatus());
        application.setStatus(newStatus);
        return applicationRepository.save(application);
    }

    // 企业拒绝投递
    public Application rejectApplication(Integer id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("投递记录不存在"));
        Integer newStatus = ApplicationStatus.reject(application.getStatus());
        application.setStatus(newStatus);
        return applicationRepository.save(application);
    }

    // 学生接受面试邀请
    public Application acceptInterview(Integer id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("投递记录不存在"));
        Integer newStatus = ApplicationStatus.acceptInterview(application.getStatus());
        application.setStatus(newStatus);
        return applicationRepository.save(application);
    }

    // 学生拒绝面试邀请
    public Application rejectInterview(Integer id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("投递记录不存在"));
        Integer newStatus = ApplicationStatus.rejectInterview(application.getStatus());
        application.setStatus(newStatus);
        return applicationRepository.save(application);
    }

    // 企业录用学生
    public Application hireStudent(Integer id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("投递记录不存在"));
        Integer newStatus = ApplicationStatus.hire(application.getStatus());
        application.setStatus(newStatus);
        return applicationRepository.save(application);
    }

    // 取消投递（仅限学生在PENDING或VIEWED状态）
    public void cancelApplication(Integer id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("投递记录不存在"));
        if (!ApplicationStatus.canStudentCancel(application.getStatus())) {
            throw new RuntimeException("当前状态不允许取消投递");
        }
        applicationRepository.deleteById(id);
    }
}
