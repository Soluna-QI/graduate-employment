package com.employment.service;

import com.employment.entity.Student;
import com.employment.repository.StudentRepository;
import com.employment.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private PasswordUtil passwordUtil;

    public Student register(Student student) {
        Optional<Student> existingStudent = studentRepository.findByStudentId(student.getStudentId());
        if (existingStudent.isPresent()) {
            throw new RuntimeException("学号已存在");
        }
        student.setPassword(passwordUtil.encode(student.getPassword()));
        if (student.getStatus() == null) {
            student.setStatus(1);
        }
        return studentRepository.save(student);
    }

    public Student login(String studentId, String password) {
        Student student = studentRepository.findByStudentId(studentId)
                .orElseThrow(() -> new RuntimeException("学号不存在"));
        if (Integer.valueOf(0).equals(student.getStatus())) {
            throw new RuntimeException("该账号已被禁用，请联系管理员");
        }
        if (!passwordUtil.matches(password, student.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        if (passwordUtil.needsUpgrade(student.getPassword())) {
            student.setPassword(passwordUtil.encode(password));
            studentRepository.save(student);
        }
        return student;
    }

    public Student getStudentById(Integer id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("学生不存在"));
    }

    public Student getStudentByStudentId(String studentId) {
        return studentRepository.findByStudentId(studentId)
                .orElseThrow(() -> new RuntimeException("学生不存在"));
    }

    public Student updateStudent(Integer id, Student student) {
        Student existingStudent = getStudentById(id);
        if (student.getName() != null) existingStudent.setName(student.getName());
        if (StringUtils.hasText(student.getPassword())) {
            existingStudent.setPassword(passwordUtil.encode(student.getPassword()));
        }
        if (student.getGender() != null) existingStudent.setGender(student.getGender());
        if (student.getPhone() != null) existingStudent.setPhone(student.getPhone());
        if (student.getEmail() != null) existingStudent.setEmail(student.getEmail());
        if (student.getMajor() != null) existingStudent.setMajor(student.getMajor());
        if (student.getGrade() != null) existingStudent.setGrade(student.getGrade());
        if (student.getClassName() != null) existingStudent.setClassName(student.getClassName());
        if (student.getCollege() != null) existingStudent.setCollege(student.getCollege());
        if (student.getCollegeId() != null) existingStudent.setCollegeId(student.getCollegeId());
        if (student.getMajorId() != null) existingStudent.setMajorId(student.getMajorId());
        if (student.getClassId() != null) existingStudent.setClassId(student.getClassId());
        if (student.getResume() != null) existingStudent.setResume(student.getResume());
        if (student.getAvatar() != null) existingStudent.setAvatar(student.getAvatar());
        if (student.getStatus() != null) existingStudent.setStatus(student.getStatus());
        return studentRepository.save(existingStudent);
    }

    public Student updateStatus(Integer id, Integer status) {
        Student student = getStudentById(id);
        student.setStatus(status);
        return studentRepository.save(student);
    }

    public void deleteStudent(Integer id) {
        if (!studentRepository.existsById(id)) {
            throw new RuntimeException("学生不存在");
        }
        studentRepository.deleteById(id);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public List<Student> searchStudents(String name, String major, String college, String grade, String keyword) {
        return studentRepository.searchStudents(name, major, college, grade, keyword);
    }
}
