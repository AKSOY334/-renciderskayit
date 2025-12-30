package com.university.courseregistration.dao;

import com.university.courseregistration.model.Waitlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WaitlistRepository extends JpaRepository<Waitlist, Long> {
    List<Waitlist> findBySection_SectionId(Long sectionId);
    List<Waitlist> findByStudent_StudentId(Long studentId);
    
    @Query("SELECT w FROM Waitlist w WHERE w.section.sectionId = :sectionId ORDER BY w.position ASC")
    List<Waitlist> findBySectionOrderByPosition(@Param("sectionId") Long sectionId);
    
    @Query("SELECT MAX(w.position) FROM Waitlist w WHERE w.section.sectionId = :sectionId")
    Integer findMaxPositionBySection(@Param("sectionId") Long sectionId);
    
    Optional<Waitlist> findByStudent_StudentIdAndSection_SectionId(Long studentId, Long sectionId);
    
    void deleteByStudent_StudentIdAndSection_SectionId(Long studentId, Long sectionId);
}

