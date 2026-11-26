package com.employment.service;

import com.employment.entity.Student;
import com.employment.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    // 学生注册
    public Student register(Student student) {
        Optional<Student> existingStudent = studentRepository.findByStudentId(student.getStudentId());
        if (existingStudent.isPresent()) {
            throw new RuntimeException("学号已存在");
        }
        return studentRepository.save(student);
    }

    // 学生登录
    public Student login(String studentId, String password) {
        Optional<Student> student = studentRepository.findByStudentId(studentId);
        if (student.isEmpty()) {
            throw new RuntimeException("学号不存在");
        }
        if (!student.get().getPassword().equals(password)) {
            throw new RuntimeException("密码错误");
        }
        return student.get();
    }

    // 根据ID获取学生信息
    public Student getStudentById(Integer id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("学生不存在"));
    }

    // 根据学号获取学生信息
    public Student getStudentByStudentId(String studentId) {
        return studentRepository.findByStudentId(studentId)
                .orElseThrow(() -> new RuntimeException("学生不存在"));
    }

    // 更新学生信息
    public Student updateStudent(Integer id, Student student) {
        Student existingStudent = getStudentById(id);
        if (student.getName() != null) existingStudent.setName(student.getName());
        if (student.getPassword() != null) existingStudent.setPassword(student.getPassword());
        if (student.getGender() != null) existingStudent.setGender(student.getGender());
        if (student.getPhone() != null) existingStudent.setPhone(student.getPhone());
        if (student.getEmail() != null) existingStudent.setEmail(student.getEmail());
        if (student.getMajor() != null) existingStudent.setMajor(student.getMajor());
        if (student.getGrade() != null) existingStudent.setGrade(student.getGrade());
        if (student.getClassName() != null) existingStudent.setClassName(student.getClassName());
        if (student.getCollege() != null) existingStudent.setCollege(student.getCollege());
        if (student.getResume() != null) existingStudent.setResume(student.getResume());
        if (student.getAvatar() != null) existingStudent.setAvatar(student.getAvatar());
        if (student.getStatus() != null) existingStudent.setStatus(student.getStatus());
        return studentRepository.save(existingStudent);
    }

    // 获取所有学生
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // 企业搜索学生简历
    public List<Student> searchStudents(String name, String major, String college, String grade, String keyword) {
        return studentRepository.searchStudents(name, major, college, grade, keyword);
    }
}
