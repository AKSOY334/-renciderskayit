package com.university.courseregistration.service;

import com.university.courseregistration.dao.InstructorRepository;
import com.university.courseregistration.model.Instructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class InstructorService {
    
    @Autowired
    private InstructorRepository instructorRepository;
    
    public List<Instructor> getAllInstructors() {
        return instructorRepository.findAll();
    }
    
    public Optional<Instructor> getInstructorById(Long instructorId) {
        return instructorRepository.findById(instructorId);
    }
    
    public Optional<Instructor> getInstructorByNumber(String employeeNumber) {
        return instructorRepository.findByEmployeeNumber(employeeNumber);
    }
    
    public Optional<Instructor> getInstructorByUserId(Long userId) {
        return instructorRepository.findByUser_UserId(userId);
    }
    
    public Instructor createInstructor(Instructor instructor) {
        if (instructorRepository.existsByEmployeeNumber(instructor.getEmployeeNumber())) {
            throw new RuntimeException("Employee number already exists");
        }
        return instructorRepository.save(instructor);
    }
    
    public Instructor updateInstructor(Long instructorId, Instructor instructorDetails) {
        Instructor instructor = instructorRepository.findById(instructorId)
            .orElseThrow(() -> new RuntimeException("Instructor not found"));
        
        instructor.setDepartment(instructorDetails.getDepartment());
        instructor.setTitle(instructorDetails.getTitle());
        
        return instructorRepository.save(instructor);
    }
}

