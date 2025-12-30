package com.university.courseregistration.dao;

import com.university.courseregistration.model.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SectionRepository extends JpaRepository<Section, Long> {
    List<Section> findByCourse_CourseId(Long courseId);
    List<Section> findByInstructor_InstructorId(Long instructorId);
    List<Section> findBySemesterAndAcademicYear(String semester, String academicYear);
    
    @Query("SELECT s FROM Section s WHERE s.course.courseCode = :courseCode AND s.semester = :semester AND s.academicYear = :academicYear")
    List<Section> findByCourseCodeAndSemester(@Param("courseCode") String courseCode, 
                                               @Param("semester") String semester, 
                                               @Param("academicYear") String academicYear);
    
    Optional<Section> findBySectionCodeAndSemesterAndAcademicYear(String sectionCode, String semester, String academicYear);
}

