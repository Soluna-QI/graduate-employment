package com.employment.service;

import com.employment.entity.Interview;
import com.employment.repository.InterviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class InterviewService {

    @Autowired
    private InterviewRepository interviewRepository;

    // 创建面试记录
    public Interview createInterview(Interview interview) {
        return interviewRepository.save(interview);
    }

    // 获取学生的面试记录
    public List<Interview> getInterviewsByStudentId(Integer studentId) {
        return interviewRepository.findByStudentId(studentId);
    }

    // 获取企业的面试记录
    public List<Interview> getInterviewsByCompanyId(Integer companyId) {
        return interviewRepository.findByCompanyId(companyId);
    }

    // 根据投递ID获取面试记录
    public List<Interview> getInterviewsByApplicationId(Integer applicationId) {
        return interviewRepository.findByApplicationId(applicationId);
    }

    // 更新面试状态
    public Interview updateInterviewStatus(Integer id, Integer status) {
        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("面试记录不存在"));
        interview.setStatus(status);
        return interviewRepository.save(interview);
    }
}
