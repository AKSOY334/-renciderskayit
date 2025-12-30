package com.university.courseregistration.service;

import com.university.courseregistration.dao.*;
import com.university.courseregistration.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class RegistrationService {
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private SectionRepository sectionRepository;
    
    @Autowired
    private StudentRegistrationRepository registrationRepository;
    
    @Autowired
    private WaitlistRepository waitlistRepository;
    
    @Autowired
    private TimetableRepository timetableRepository;
    
    @Autowired
    private CourseRepository courseRepository;
    
    public RegistrationResult registerStudentToSection(Long studentId, Long sectionId) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        Section section = sectionRepository.findById(sectionId)
            .orElseThrow(() -> new RuntimeException("Section not found"));
        
        // Kontrol 1: Öğrenci zaten kayıtlı mı?
        Optional<StudentRegistration> existingReg = registrationRepository
            .findActiveRegistration(studentId, sectionId);
        if (existingReg.isPresent()) {
            return new RegistrationResult(false, "ALREADY_REGISTERED", 
                "Öğrenci bu derse zaten kayıtlı");
        }
        
        // Kontrol 2: Önkoşul kontrolü
        if (!checkPrerequisites(studentId, section.getCourse().getCourseId())) {
            return new RegistrationResult(false, "PREREQUISITE_NOT_MET", 
                "Ders önkoşulları karşılanmamış");
        }
        
        // Kontrol 3: Zaman çakışması kontrolü
        List<Timetable> sectionTimetables = timetableRepository.findBySection_SectionId(sectionId);
        for (Timetable timetable : sectionTimetables) {
            if (hasTimeConflict(studentId, timetable)) {
                return new RegistrationResult(false, "TIME_CONFLICT", 
                    "Ders saati mevcut derslerle çakışıyor");
            }
        }
        
        // Kontrol 4: Kontenjan kontrolü (3 kişi sınırı)
        if (section.getEnrolledCount() >= section.getQuota()) {
            return new RegistrationResult(false, "QUOTA_FULL", 
                "❌ Kontenjan dolu! Bu derse kayıt olamazsınız.");
        }
        
        // Kayıt oluştur - PENDING (Onay Bekliyor) olarak
        StudentRegistration registration = new StudentRegistration();
        registration.setStudent(student);
        registration.setSection(section);
        registration.setStatus(StudentRegistration.RegistrationStatus.PENDING);
        registrationRepository.save(registration);
        
        return new RegistrationResult(true, "PENDING", "Ders kaydı alındı, onay bekleniyor");
    }
    
    public RegistrationResult dropStudentFromSection(Long studentId, Long sectionId) {
        StudentRegistration registration = registrationRepository
            .findActiveRegistration(studentId, sectionId)
            .orElseThrow(() -> new RuntimeException("Registration not found"));
        
        Section section = registration.getSection();
        
        if (registration.getStatus() == StudentRegistration.RegistrationStatus.WAITLISTED) {
            // Bekleme listesinden çıkar
            waitlistRepository.deleteByStudent_StudentIdAndSection_SectionId(studentId, sectionId);
            section.setWaitlistCount(section.getWaitlistCount() - 1);
        } else {
            // Normal kayıttan çıkar
            section.setEnrolledCount(section.getEnrolledCount() - 1);
            if (section.getStatus() == Section.SectionStatus.CLOSED) {
                section.setStatus(Section.SectionStatus.OPEN);
            }
            
            // Bekleme listesindeki ilk öğrenciyi kaydet
            promoteFromWaitlist(sectionId);
        }
        
        registration.setStatus(StudentRegistration.RegistrationStatus.DROPPED);
        registrationRepository.save(registration);
        sectionRepository.save(section);
        
        return new RegistrationResult(true, "SUCCESS", "Ders kaydı iptal edildi");
    }
    
    private boolean checkPrerequisites(Long studentId, Long courseId) {
        // Basitleştirilmiş önkoşul kontrolü
        // Gerçek uygulamada daha detaylı kontrol yapılmalı
        Course course = courseRepository.findById(courseId).orElse(null);
        if (course == null) return false;
        
        // Öğrencinin tamamladığı dersleri kontrol et
        List<StudentRegistration> completedCourses = registrationRepository
            .findByStudent_StudentId(studentId);
        
        // Burada önkoşul kontrolü yapılabilir
        // Şimdilik true döndürüyoruz
        return true;
    }
    
    private boolean hasTimeConflict(Long studentId, Timetable newTimetable) {
        List<StudentRegistration> registrations = registrationRepository
            .findRegisteredCourses(studentId);
        
        for (StudentRegistration reg : registrations) {
            List<Timetable> existingTimetables = timetableRepository
                .findBySection_SectionId(reg.getSection().getSectionId());
            
            for (Timetable existing : existingTimetables) {
                if (existing.getDayOfWeek() == newTimetable.getDayOfWeek()) {
                    LocalTime newStart = newTimetable.getStartTime();
                    LocalTime newEnd = newTimetable.getEndTime();
                    LocalTime existingStart = existing.getStartTime();
                    LocalTime existingEnd = existing.getEndTime();
                    
                    // Zaman çakışması kontrolü
                    if ((newStart.isBefore(existingEnd) && newEnd.isAfter(existingStart))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    private void addToWaitlist(Long studentId, Long sectionId) {
        Integer maxPosition = waitlistRepository.findMaxPositionBySection(sectionId);
        int newPosition = (maxPosition == null) ? 1 : maxPosition + 1;
        
        Waitlist waitlist = new Waitlist();
        waitlist.setStudent(studentRepository.findById(studentId).orElseThrow());
        waitlist.setSection(sectionRepository.findById(sectionId).orElseThrow());
        waitlist.setPosition(newPosition);
        waitlistRepository.save(waitlist);
        
        Section section = sectionRepository.findById(sectionId).orElseThrow();
        section.setWaitlistCount(section.getWaitlistCount() + 1);
        sectionRepository.save(section);
    }
    
    private void promoteFromWaitlist(Long sectionId) {
        List<Waitlist> waitlist = waitlistRepository.findBySectionOrderByPosition(sectionId);
        if (!waitlist.isEmpty()) {
            Waitlist first = waitlist.get(0);
            StudentRegistration registration = registrationRepository
                .findActiveRegistration(first.getStudent().getStudentId(), sectionId)
                .orElse(null);
            
            if (registration != null) {
                registration.setStatus(StudentRegistration.RegistrationStatus.REGISTERED);
                registrationRepository.save(registration);
                
                waitlistRepository.delete(first);
                
                Section section = sectionRepository.findById(sectionId).orElseThrow();
                section.setEnrolledCount(section.getEnrolledCount() + 1);
                section.setWaitlistCount(section.getWaitlistCount() - 1);
                if (section.getEnrolledCount() >= section.getQuota()) {
                    section.setStatus(Section.SectionStatus.CLOSED);
                }
                sectionRepository.save(section);
            }
        }
    }
    
    public List<StudentRegistration> getStudentRegistrations(Long studentId) {
        return registrationRepository.findByStudent_StudentId(studentId);
    }
    
    public static class RegistrationResult {
        private boolean success;
        private String code;
        private String message;
        
        public RegistrationResult(boolean success, String code, String message) {
            this.success = success;
            this.code = code;
            this.message = message;
        }
        
        public boolean isSuccess() { return success; }
        public String getCode() { return code; }
        public String getMessage() { return message; }
    }
}

