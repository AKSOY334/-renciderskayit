package com.university.courseregistration.controller;

import com.university.courseregistration.dao.*;
import com.university.courseregistration.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/stats")
@CrossOrigin(origins = "*")
public class StatsController {
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private InstructorRepository instructorRepository;
    
    @Autowired
    private CourseRepository courseRepository;
    
    @Autowired
    private StudentRegistrationRepository registrationRepository;
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalStudents", studentRepository.count());
        stats.put("totalInstructors", instructorRepository.count());
        stats.put("totalCourses", courseRepository.count());
        stats.put("totalRegistrations", registrationRepository.count());
        
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/students")
    public ResponseEntity<List<Map<String, Object>>> getStudentsList() {
        List<Student> students = studentRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (Student s : students) {
            Map<String, Object> info = new HashMap<>();
            info.put("name", s.getUser().getFirstName() + " " + s.getUser().getLastName());
            info.put("department", s.getDepartment());
            result.add(info);
        }
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/instructors")
    public ResponseEntity<List<Map<String, Object>>> getInstructorsList() {
        List<Instructor> instructors = instructorRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (Instructor i : instructors) {
            Map<String, Object> info = new HashMap<>();
            info.put("name", i.getUser().getFirstName() + " " + i.getUser().getLastName());
            info.put("title", i.getTitle());
            info.put("department", i.getDepartment());
            result.add(info);
        }
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/courses")
    public ResponseEntity<List<Map<String, Object>>> getCoursesList() {
        List<Course> courses = courseRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (Course c : courses) {
            Map<String, Object> info = new HashMap<>();
            info.put("name", c.getCourseName());
            info.put("department", c.getDepartment());
            result.add(info);
        }
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/registrations")
    public ResponseEntity<List<Map<String, Object>>> getRegistrationsList() {
        List<StudentRegistration> registrations = registrationRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (StudentRegistration r : registrations) {
            if (r.getStatus() == StudentRegistration.RegistrationStatus.REGISTERED) {
                Map<String, Object> info = new HashMap<>();
                info.put("student", r.getStudent().getUser().getFirstName() + " " + r.getStudent().getUser().getLastName());
                info.put("course", r.getSection().getCourse().getCourseName());
                result.add(info);
            }
        }
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/admin/all-registrations")
    public ResponseEntity<List<Map<String, Object>>> getAllRegistrationsForAdmin() {
        List<StudentRegistration> registrations = registrationRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        
        // Sadece PENDING (Onay Bekleyen) kayıtları göster
        for (StudentRegistration r : registrations) {
            if (r.getStatus() == StudentRegistration.RegistrationStatus.PENDING) {
                Map<String, Object> info = new HashMap<>();
                info.put("registrationId", r.getRegistrationId());
                info.put("studentName", r.getStudent().getUser().getFirstName() + " " + r.getStudent().getUser().getLastName());
                info.put("courseName", r.getSection().getCourse().getCourseName());
                info.put("department", r.getSection().getCourse().getDepartment());
                info.put("status", r.getStatus().name());
                info.put("registrationDate", r.getRegistrationDate() != null ? r.getRegistrationDate().toString() : "N/A");
                result.add(info);
            }
        }
        return ResponseEntity.ok(result);
    }
}

