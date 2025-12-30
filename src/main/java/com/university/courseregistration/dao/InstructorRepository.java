package com.university.courseregistration.dao;

import com.university.courseregistration.model.Instructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InstructorRepository extends JpaRepository<Instructor, Long> {
    Optional<Instructor> findByEmployeeNumber(String employeeNumber);
    Optional<Instructor> findByUser_UserId(Long userId);
    boolean existsByEmployeeNumber(String employeeNumber);
}

