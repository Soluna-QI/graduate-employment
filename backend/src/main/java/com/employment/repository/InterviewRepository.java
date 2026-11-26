package com.employment.repository;

import com.employment.entity.Interview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InterviewRepository extends JpaRepository<Interview, Integer> {
    List<Interview> findByStudentId(Integer studentId);
    List<Interview> findByCompanyId(Integer companyId);
    List<Interview> findByApplicationId(Integer applicationId);
}
