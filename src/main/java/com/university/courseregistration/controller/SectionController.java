package com.university.courseregistration.controller;

import com.university.courseregistration.dao.StudentRegistrationRepository;
import com.university.courseregistration.model.Section;
import com.university.courseregistration.model.StudentRegistration;
import com.university.courseregistration.service.SectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sections")
@CrossOrigin(origins = "*")
public class SectionController {
    
    @Autowired
    private SectionService sectionService;
    
    @Autowired
    private StudentRegistrationRepository registrationRepository;
    
    @GetMapping
    public ResponseEntity<List<Section>> getAllSections() {
        return ResponseEntity.ok(sectionService.getAllSections());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getSectionById(@PathVariable Long id) {
        return sectionService.getSectionById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Section>> getSectionsByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(sectionService.getSectionsByCourse(courseId));
    }
    
    @GetMapping("/instructor/{instructorId}")
    public ResponseEntity<List<Section>> getSectionsByInstructor(@PathVariable Long instructorId) {
        return ResponseEntity.ok(sectionService.getSectionsByInstructor(instructorId));
    }
    
    @GetMapping("/semester")
    public ResponseEntity<List<Section>> getSectionsBySemester(
            @RequestParam String semester, 
            @RequestParam String academicYear) {
        return ResponseEntity.ok(sectionService.getSectionsBySemester(semester, academicYear));
    }
    
    @PostMapping
    public ResponseEntity<?> createSection(@RequestBody Section section) {
        try {
            Section created = sectionService.createSection(section);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(400).body(error);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateSection(@PathVariable Long id, @RequestBody Section section) {
        try {
            Section updated = sectionService.updateSection(id, section);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(400).body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSection(@PathVariable Long id) {
        try {
            sectionService.deleteSection(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Section deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(400).body(error);
        }
    }
    
    @GetMapping("/{sectionId}/students")
    public ResponseEntity<List<Map<String, Object>>> getStudentsBySection(@PathVariable Long sectionId) {
        List<StudentRegistration> registrations = registrationRepository.findBySection_SectionId(sectionId);
        List<Map<String, Object>> students = new ArrayList<>();
        
        for (StudentRegistration reg : registrations) {
            if (reg.getStatus() == StudentRegistration.RegistrationStatus.REGISTERED) {
                Map<String, Object> studentInfo = new HashMap<>();
                studentInfo.put("studentId", reg.getStudent().getStudentId());
                studentInfo.put("studentNumber", reg.getStudent().getStudentNumber());
                studentInfo.put("firstName", reg.getStudent().getUser().getFirstName());
                studentInfo.put("lastName", reg.getStudent().getUser().getLastName());
                studentInfo.put("email", reg.getStudent().getUser().getEmail());
                studentInfo.put("grade", reg.getGrade());
                students.add(studentInfo);
            }
        }
        
        return ResponseEntity.ok(students);
    }
}

