package com.university.courseregistration.controller;

import com.university.courseregistration.model.Instructor;
import com.university.courseregistration.service.InstructorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/instructors")
@CrossOrigin(origins = "*")
public class InstructorController {
    
    @Autowired
    private InstructorService instructorService;
    
    @GetMapping
    public ResponseEntity<List<Instructor>> getAllInstructors() {
        return ResponseEntity.ok(instructorService.getAllInstructors());
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getInstructorByUserId(@PathVariable Long userId) {
        Optional<Instructor> instructor = instructorService.getInstructorByUserId(userId);
        if (instructor.isPresent()) {
            Map<String, Object> response = new HashMap<>();
            response.put("instructorId", instructor.get().getInstructorId());
            response.put("employeeNumber", instructor.get().getEmployeeNumber());
            response.put("department", instructor.get().getDepartment());
            response.put("title", instructor.get().getTitle());
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getInstructorById(@PathVariable Long id) {
        return instructorService.getInstructorById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}

