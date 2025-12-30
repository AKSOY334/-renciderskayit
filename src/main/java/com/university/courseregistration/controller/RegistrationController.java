package com.university.courseregistration.controller;

import com.university.courseregistration.dao.CourseRepository;
import com.university.courseregistration.dao.SectionRepository;
import com.university.courseregistration.dao.StudentRepository;
import com.university.courseregistration.dao.StudentRegistrationRepository;
import com.university.courseregistration.model.Course;
import com.university.courseregistration.model.Section;
import com.university.courseregistration.model.Student;
import com.university.courseregistration.model.StudentRegistration;
import com.university.courseregistration.service.RegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/registrations")
@CrossOrigin(origins = "*")
public class RegistrationController {
    
    @Autowired
    private RegistrationService registrationService;
    
    @Autowired
    private StudentRegistrationRepository registrationRepository;
    
    @Autowired
    private CourseRepository courseRepository;
    
    @Autowired
    private SectionRepository sectionRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @PostMapping("/register")
    public ResponseEntity<?> registerStudent(@RequestBody Map<String, Long> request) {
        try {
            Long studentId = request.get("studentId");
            Long sectionId = request.get("sectionId");
            
            RegistrationService.RegistrationResult result = 
                registrationService.registerStudentToSection(studentId, sectionId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", result.isSuccess());
            response.put("code", result.getCode());
            response.put("message", result.getMessage());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(400).body(error);
        }
    }
    
    @PostMapping("/drop")
    public ResponseEntity<?> dropStudent(@RequestBody Map<String, Long> request) {
        try {
            Long studentId = request.get("studentId");
            Long sectionId = request.get("sectionId");
            
            RegistrationService.RegistrationResult result = 
                registrationService.dropStudentFromSection(studentId, sectionId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", result.isSuccess());
            response.put("code", result.getCode());
            response.put("message", result.getMessage());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(400).body(error);
        }
    }
    
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<StudentRegistration>> getStudentRegistrations(@PathVariable Long studentId) {
        return ResponseEntity.ok(registrationService.getStudentRegistrations(studentId));
    }
    
    @PostMapping("/approve")
    public ResponseEntity<?> approveRegistration(@RequestBody Map<String, Long> request) {
        try {
            Long registrationId = request.get("registrationId");
            
            Optional<StudentRegistration> regOpt = registrationRepository.findById(registrationId);
            if (regOpt.isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Kayıt bulunamadı");
                return ResponseEntity.status(404).body(error);
            }
            
            StudentRegistration reg = regOpt.get();
            reg.setStatus(StudentRegistration.RegistrationStatus.REGISTERED);
            registrationRepository.save(reg);
            
            // Kontenjan sayacını güncelle
            Section section = reg.getSection();
            section.setEnrolledCount(section.getEnrolledCount() + 1);
            if (section.getEnrolledCount() >= section.getQuota()) {
                section.setStatus(Section.SectionStatus.CLOSED);
            }
            sectionRepository.save(section);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Kayıt onaylandı");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(400).body(error);
        }
    }
    
    // Öğrenci için: Ders ekle ve kayıt ol
    @PostMapping("/add-course")
    public ResponseEntity<?> addCourseAndRegister(@RequestBody Map<String, Object> request) {
        try {
            Long studentId = Long.valueOf(request.get("studentId").toString());
            String courseName = request.get("courseName").toString();
            String department = request.get("department").toString();
            Integer credits = Integer.valueOf(request.get("credits").toString());
            
            // Öğrenciyi bul
            Optional<Student> studentOpt = studentRepository.findById(studentId);
            if (studentOpt.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Öğrenci bulunamadı");
                return ResponseEntity.status(404).body(error);
            }
            
            // Otomatik ders kodu oluştur
            String courseCode = "DERS" + System.currentTimeMillis();
            
            // 1. Ders oluştur
            Course course = new Course();
            course.setCourseCode(courseCode);
            course.setCourseName(courseName);
            course.setDepartment(department);
            course.setCredits(credits);
            course.setDescription("");
            course = courseRepository.save(course);
            
            // 2. Section oluştur
            Section section = new Section();
            section.setCourse(course);
            section.setSectionCode(courseCode + "-01");
            section.setSemester("FALL");
            section.setAcademicYear("2024-2025");
            section.setQuota(30);
            section.setEnrolledCount(1);
            section.setWaitlistCount(0);
            section.setStatus(Section.SectionStatus.OPEN);
            section = sectionRepository.save(section);
            
            // 3. Kayıt oluştur
            StudentRegistration registration = new StudentRegistration();
            registration.setStudent(studentOpt.get());
            registration.setSection(section);
            registration.setStatus(StudentRegistration.RegistrationStatus.REGISTERED);
            registrationRepository.save(registration);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", courseName + " dersine kayıt oldunuz!");
            response.put("courseId", course.getCourseId());
            response.put("sectionId", section.getSectionId());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(400).body(error);
        }
    }
    
    @PostMapping("/grade")
    public ResponseEntity<?> updateGrade(@RequestBody Map<String, Object> request) {
        try {
            Long studentId = Long.valueOf(request.get("studentId").toString());
            Long sectionId = Long.valueOf(request.get("sectionId").toString());
            String grade = request.get("grade").toString();
            
            Optional<StudentRegistration> regOpt = registrationRepository
                .findActiveRegistration(studentId, sectionId);
            
            if (regOpt.isPresent()) {
                StudentRegistration reg = regOpt.get();
                reg.setGrade(grade);
                registrationRepository.save(reg);
                
                Map<String, String> response = new HashMap<>();
                response.put("message", "Not kaydedildi");
                return ResponseEntity.ok(response);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Kayıt bulunamadı");
                return ResponseEntity.status(404).body(error);
            }
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(400).body(error);
        }
    }
}

