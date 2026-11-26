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

    // Create an interview record
    public Interview createInterview(Interview interview) {
        return interviewRepository.save(interview);
    }

    // Get interviews for a student
    public List<Interview> getInterviewsByStudentId(Integer studentId) {
        return interviewRepository.findByStudentId(studentId);
    }

    // Get interviews for a company
    public List<Interview> getInterviewsByCompanyId(Integer companyId) {
        return interviewRepository.findByCompanyId(companyId);
    }

    // Get interviews by application ID
    public List<Interview> getInterviewsByApplicationId(Integer applicationId) {
        return interviewRepository.findByApplicationId(applicationId);
    }

    // Update interview status
    public Interview updateInterviewStatus(Integer id, Integer status) {
        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("面试记录不存在"));
        interview.setStatus(status);
        return interviewRepository.save(interview);
    }
}
