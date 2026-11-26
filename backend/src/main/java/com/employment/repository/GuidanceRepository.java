package com.employment.repository;

import com.employment.entity.Guidance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GuidanceRepository extends JpaRepository<Guidance, Integer> {
    List<Guidance> findByStatusOrderByCreateTimeDesc(Integer status);
    List<Guidance> findByTeacherIdAndStatusOrderByCreateTimeDesc(Integer teacherId, Integer status);
    List<Guidance> findByCategoryAndStatusOrderByCreateTimeDesc(String category, Integer status);
}
