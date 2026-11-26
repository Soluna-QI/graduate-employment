package com.employment.repository;

import com.employment.entity.InterviewFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InterviewFeedbackRepository extends JpaRepository<InterviewFeedback, Integer> {
    List<InterviewFeedback> findByApplicationIdOrderByCreateTimeDesc(Integer applicationId);
}
