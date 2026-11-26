package com.employment.repository;

import com.employment.entity.EmploymentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmploymentRecordRepository extends JpaRepository<EmploymentRecord, Integer> {
    List<EmploymentRecord> findByStudentIdOrderByCreateTimeDesc(Integer studentId);
    List<EmploymentRecord> findByCompanyIdOrderByCreateTimeDesc(Integer companyId);
    List<EmploymentRecord> findByTeacherIdOrderByCreateTimeDesc(Integer teacherId);
    Optional<EmploymentRecord> findByStudentIdAndEmploymentStatus(Integer studentId, Integer employmentStatus);
}
