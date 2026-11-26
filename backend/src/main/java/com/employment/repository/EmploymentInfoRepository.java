package com.employment.repository;

import com.employment.entity.EmploymentInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EmploymentInfoRepository extends JpaRepository<EmploymentInfo, Integer> {
    List<EmploymentInfo> findByStatusOrderByCreateTimeDesc(Integer status);
    List<EmploymentInfo> findByInfoTypeAndStatusOrderByCreateTimeDesc(String infoType, Integer status);
}
