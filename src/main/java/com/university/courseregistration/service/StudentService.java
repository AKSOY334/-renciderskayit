package com.university.courseregistration.service;

import com.university.courseregistration.dao.StudentRepository;
import com.university.courseregistration.model.Student;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class StudentService {
    
    @Autowired
    private StudentRepository studentRepository;
    
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }
    
    public Optional<Student> getStudentById(Long studentId) {
        return studentRepository.findById(studentId);
    }
    
    public Optional<Student> getStudentByNumber(String studentNumber) {
        return studentRepository.findByStudentNumber(studentNumber);
    }
    
    public Optional<Student> getStudentByUserId(Long userId) {
        return studentRepository.findByUser_UserId(userId);
    }
    
    public Student createStudent(Student student) {
        if (studentRepository.existsByStudentNumber(student.getStudentNumber())) {
            throw new RuntimeException("Student number already exists");
        }
        return studentRepository.save(student);
    }
    
    public Student updateStudent(Long studentId, Student studentDetails) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        student.setDepartment(studentDetails.getDepartment());
        student.setGrade(studentDetails.getGrade());
        student.setGpa(studentDetails.getGpa());
        
        return studentRepository.save(student);
    }
}

