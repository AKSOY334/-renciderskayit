package com.university.courseregistration.controller;

import com.university.courseregistration.model.Student;
import com.university.courseregistration.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*")
public class StudentController {
    
    @Autowired
    private StudentService studentService;
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getStudentByUserId(@PathVariable Long userId) {
        Optional<Student> student = studentService.getStudentByUserId(userId);
        if (student.isPresent()) {
            Map<String, Object> response = new HashMap<>();
            response.put("studentId", student.get().getStudentId());
            response.put("studentNumber", student.get().getStudentNumber());
            response.put("department", student.get().getDepartment());
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getStudentById(@PathVariable Long id) {
        return studentService.getStudentById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}

