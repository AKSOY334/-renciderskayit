package com.university.courseregistration.service;

import com.university.courseregistration.dao.SectionRepository;
import com.university.courseregistration.model.Section;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SectionService {
    
    @Autowired
    private SectionRepository sectionRepository;
    
    public List<Section> getAllSections() {
        return sectionRepository.findAll();
    }
    
    public Optional<Section> getSectionById(Long sectionId) {
        return sectionRepository.findById(sectionId);
    }
    
    public List<Section> getSectionsByCourse(Long courseId) {
        return sectionRepository.findByCourse_CourseId(courseId);
    }
    
    public List<Section> getSectionsByInstructor(Long instructorId) {
        return sectionRepository.findByInstructor_InstructorId(instructorId);
    }
    
    public List<Section> getSectionsBySemester(String semester, String academicYear) {
        return sectionRepository.findBySemesterAndAcademicYear(semester, academicYear);
    }
    
    public Section createSection(Section section) {
        // Kontrol: Aynı ders, bölüm, dönem kombinasyonu var mı?
        Optional<Section> existing = sectionRepository.findBySectionCodeAndSemesterAndAcademicYear(
            section.getSectionCode(), section.getSemester(), section.getAcademicYear());
        if (existing.isPresent()) {
            throw new RuntimeException("Section already exists for this semester");
        }
        
        if (section.getEnrolledCount() == null) {
            section.setEnrolledCount(0);
        }
        if (section.getWaitlistCount() == null) {
            section.setWaitlistCount(0);
        }
        if (section.getStatus() == null) {
            section.setStatus(Section.SectionStatus.OPEN);
        }
        
        return sectionRepository.save(section);
    }
    
    public Section updateSection(Long sectionId, Section sectionDetails) {
        Section section = sectionRepository.findById(sectionId)
            .orElseThrow(() -> new RuntimeException("Section not found"));
        
        section.setQuota(sectionDetails.getQuota());
        section.setInstructor(sectionDetails.getInstructor());
        section.setStatus(sectionDetails.getStatus());
        
        return sectionRepository.save(section);
    }
    
    public void deleteSection(Long sectionId) {
        if (!sectionRepository.existsById(sectionId)) {
            throw new RuntimeException("Section not found");
        }
        sectionRepository.deleteById(sectionId);
    }
}

