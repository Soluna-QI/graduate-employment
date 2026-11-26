package com.employment.repository;

import com.employment.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Integer> {
    Optional<Student> findByStudentId(String studentId);
    Optional<Student> findByEmail(String email);

    // Search student resumes for companies
    @Query("SELECT s FROM Student s WHERE " +
           "(:name IS NULL OR s.name LIKE %:name%) AND " +
           "(:major IS NULL OR s.major LIKE %:major%) AND " +
           "(:college IS NULL OR s.college LIKE %:college%) AND " +
           "(:grade IS NULL OR s.grade = :grade) AND " +
           "(:keyword IS NULL OR s.resume LIKE %:keyword%) AND " +
           "s.status = 1")
    List<Student> searchStudents(
            @Param("name") String name,
            @Param("major") String major,
            @Param("college") String college,
            @Param("grade") String grade,
            @Param("keyword") String keyword
    );
}
