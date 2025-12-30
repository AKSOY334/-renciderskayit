package com.university.courseregistration.service;

import com.university.courseregistration.dao.SectionRepository;
import com.university.courseregistration.dao.TimetableRepository;
import com.university.courseregistration.model.Section;
import com.university.courseregistration.model.Timetable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TimetableService {
    
    @Autowired
    private TimetableRepository timetableRepository;
    
    @Autowired
    private SectionRepository sectionRepository;
    
    public List<Timetable> getTimetablesBySection(Long sectionId) {
        return timetableRepository.findBySection_SectionId(sectionId);
    }
    
    public Timetable createTimetable(Timetable timetable) {
        // Çakışma kontrolü
        List<Timetable> conflicts = timetableRepository.findConflictingTimetables(
            timetable.getDayOfWeek(), 
            timetable.getStartTime(), 
            timetable.getEndTime());
        
        // Aynı derslikte çakışma var mı kontrol et
        if (timetable.getRoom() != null) {
            for (Timetable conflict : conflicts) {
                if (conflict.getRoom() != null && 
                    conflict.getRoom().getRoomId().equals(timetable.getRoom().getRoomId()) &&
                    !conflict.getSection().getSectionId().equals(timetable.getSection().getSectionId())) {
                    throw new RuntimeException("Room is already occupied at this time");
                }
            }
        }
        
        return timetableRepository.save(timetable);
    }
    
    public void deleteTimetable(Long timetableId) {
        timetableRepository.deleteById(timetableId);
    }
    
    public List<Timetable> getConflictingTimetables(Timetable.DayOfWeek dayOfWeek, 
                                                    java.time.LocalTime startTime, 
                                                    java.time.LocalTime endTime) {
        return timetableRepository.findConflictingTimetables(dayOfWeek, startTime, endTime);
    }
}

