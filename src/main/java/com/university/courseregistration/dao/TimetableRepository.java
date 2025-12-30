package com.university.courseregistration.dao;

import com.university.courseregistration.model.Timetable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;

@Repository
public interface TimetableRepository extends JpaRepository<Timetable, Long> {
    List<Timetable> findBySection_SectionId(Long sectionId);
    
    @Query("SELECT t FROM Timetable t WHERE t.dayOfWeek = :dayOfWeek " +
           "AND ((t.startTime <= :startTime AND t.endTime > :startTime) OR " +
           "(t.startTime < :endTime AND t.endTime >= :endTime) OR " +
           "(t.startTime >= :startTime AND t.endTime <= :endTime))")
    List<Timetable> findConflictingTimetables(@Param("dayOfWeek") Timetable.DayOfWeek dayOfWeek,
                                               @Param("startTime") LocalTime startTime,
                                               @Param("endTime") LocalTime endTime);
}

