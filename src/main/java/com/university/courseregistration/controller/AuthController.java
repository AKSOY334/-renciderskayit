package com.university.courseregistration.controller;

import com.university.courseregistration.dao.StudentRepository;
import com.university.courseregistration.dto.LoginRequest;
import com.university.courseregistration.dto.LoginResponse;
import com.university.courseregistration.model.Student;
import com.university.courseregistration.model.User;
import com.university.courseregistration.service.AuthService;
import com.university.courseregistration.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            Optional<User> userOpt = authService.authenticate(request.getUsername(), request.getPassword());
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
                return ResponseEntity.ok(new LoginResponse(token, user.getUsername(), 
                    user.getRole().name(), user.getUserId(), user.getFirstName(), "Login successful"));
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Invalid username or password");
                return ResponseEntity.status(401).body(error);
            }
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> request) {
        try {
            User.UserRole role = User.UserRole.valueOf(request.get("role").toUpperCase());
            User user = authService.registerUser(
                request.get("username"),
                request.get("password"),
                request.get("email"),
                request.get("firstName"),
                request.get("lastName"),
                role
            );
            
            // Eğer öğrenci ise Student tablosuna da ekle
            if (role == User.UserRole.STUDENT) {
                Student student = new Student();
                student.setUser(user);
                student.setStudentNumber("STU" + System.currentTimeMillis());
                student.setDepartment("Genel");
                student.setGrade(1);
                student.setGpa(new BigDecimal("0.00"));
                studentRepository.save(student);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "User registered successfully");
            response.put("userId", user.getUserId());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(400).body(error);
        }
    }
}

