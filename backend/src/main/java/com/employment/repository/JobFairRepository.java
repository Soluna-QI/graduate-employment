package com.employment.repository;

import com.employment.entity.JobFair;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface JobFairRepository extends JpaRepository<JobFair, Integer> {
    List<JobFair> findByStatusOrderByFairTimeDesc(Integer status);
    List<JobFair> findByStatusAndFairTimeAfterOrderByFairTimeAsc(Integer status, LocalDateTime date);
}
