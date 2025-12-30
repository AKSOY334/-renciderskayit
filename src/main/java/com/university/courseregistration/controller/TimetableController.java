package com.university.courseregistration.controller;

import com.university.courseregistration.model.Timetable;
import com.university.courseregistration.service.TimetableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/timetables")
@CrossOrigin(origins = "*")
public class TimetableController {
    
    @Autowired
    private TimetableService timetableService;
    
    @GetMapping("/section/{sectionId}")
    public ResponseEntity<List<Timetable>> getTimetablesBySection(@PathVariable Long sectionId) {
        return ResponseEntity.ok(timetableService.getTimetablesBySection(sectionId));
    }
}

