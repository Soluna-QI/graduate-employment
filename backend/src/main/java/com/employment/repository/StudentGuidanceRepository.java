package com.employment.repository;

import com.employment.entity.StudentGuidance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentGuidanceRepository extends JpaRepository<StudentGuidance, Integer> {
    
    List<StudentGuidance> findByStudentId(Integer studentId);
    
    List<StudentGuidance> findByTeacherId(Integer teacherId);
    
    @Query("SELECT sg FROM StudentGuidance sg WHERE sg.teacherId = :teacherId ORDER BY sg.createTime DESC")
    List<StudentGuidance> findByTeacherIdOrderByCreateTime(@Param("teacherId") Integer teacherId);
    
    @Query("SELECT sg FROM StudentGuidance sg WHERE sg.studentId IN :studentIds ORDER BY sg.createTime DESC")
    List<StudentGuidance> findByStudentIds(@Param("studentIds") List<Integer> studentIds);
}
