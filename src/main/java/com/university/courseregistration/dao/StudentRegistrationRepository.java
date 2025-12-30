package com.university.courseregistration.dao;

import com.university.courseregistration.model.StudentRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRegistrationRepository extends JpaRepository<StudentRegistration, Long> {
    List<StudentRegistration> findByStudent_StudentId(Long studentId);
    List<StudentRegistration> findBySection_SectionId(Long sectionId);
    
    @Query("SELECT sr FROM StudentRegistration sr WHERE sr.student.studentId = :studentId " +
           "AND sr.section.sectionId = :sectionId " +
           "AND sr.status IN ('REGISTERED', 'WAITLISTED')")
    Optional<StudentRegistration> findActiveRegistration(@Param("studentId") Long studentId, 
                                                         @Param("sectionId") Long sectionId);
    
    @Query("SELECT sr FROM StudentRegistration sr WHERE sr.student.studentId = :studentId " +
           "AND sr.status = 'REGISTERED'")
    List<StudentRegistration> findRegisteredCourses(@Param("studentId") Long studentId);
    
    boolean existsByStudent_StudentIdAndSection_SectionIdAndStatusIn(
        Long studentId, Long sectionId, List<StudentRegistration.RegistrationStatus> statuses);
}

