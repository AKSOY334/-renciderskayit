package com.university.courseregistration.config;

import com.university.courseregistration.dao.*;
import com.university.courseregistration.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalTime;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private InstructorRepository instructorRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private SectionRepository sectionRepository;

    @Autowired
    private TimetableRepository timetableRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Eğer veriler zaten varsa yükleme
        if (userRepository.count() > 0) {
            System.out.println("Veriler zaten mevcut, yükleme atlandı.");
            return;
        }

        System.out.println("Örnek veriler yükleniyor...");

        // Kullanıcılar oluştur (sadece admin)
        User admin = createUser("admin", "password123", "admin@university.edu", "Admin", "User", User.UserRole.ADMIN);
        
        // 8 Eğitmen (her ders için bir eğitmen)
        User instructorUser1 = createUser("instructor1", "password123", "instructor1@university.edu", "Prof. Dr. Mehmet", "Kaya", User.UserRole.INSTRUCTOR);
        User instructorUser2 = createUser("instructor2", "password123", "instructor2@university.edu", "Doç. Dr. Fatma", "Şahin", User.UserRole.INSTRUCTOR);
        User instructorUser3 = createUser("instructor3", "password123", "instructor3@university.edu", "Prof. Dr. Ali", "Yıldız", User.UserRole.INSTRUCTOR);
        User instructorUser4 = createUser("instructor4", "password123", "instructor4@university.edu", "Dr. Zeynep", "Arslan", User.UserRole.INSTRUCTOR);
        User instructorUser5 = createUser("instructor5", "password123", "instructor5@university.edu", "Prof. Dr. Mustafa", "Öztürk", User.UserRole.INSTRUCTOR);
        User instructorUser6 = createUser("instructor6", "password123", "instructor6@university.edu", "Doç. Dr. Elif", "Çelik", User.UserRole.INSTRUCTOR);
        User instructorUser7 = createUser("instructor7", "password123", "instructor7@university.edu", "Dr. Hasan", "Koç", User.UserRole.INSTRUCTOR);
        User instructorUser8 = createUser("instructor8", "password123", "instructor8@university.edu", "Prof. Dr. Selin", "Aydın", User.UserRole.INSTRUCTOR);

        // Öğretim Üyeleri (8 eğitmen)
        Instructor instructor1 = createInstructor(instructorUser1, "INS001", "Bilgisayar Mühendisliği", "Profesör");
        Instructor instructor2 = createInstructor(instructorUser2, "INS002", "Elektrik Mühendisliği", "Doçent");
        Instructor instructor3 = createInstructor(instructorUser3, "INS003", "Bilgisayar Mühendisliği", "Profesör");
        Instructor instructor4 = createInstructor(instructorUser4, "INS004", "Matematik", "Doktor");
        Instructor instructor5 = createInstructor(instructorUser5, "INS005", "Fizik", "Profesör");
        Instructor instructor6 = createInstructor(instructorUser6, "INS006", "Bilgisayar Mühendisliği", "Doçent");
        Instructor instructor7 = createInstructor(instructorUser7, "INS007", "Bilgisayar Mühendisliği", "Doktor");
        Instructor instructor8 = createInstructor(instructorUser8, "INS008", "Matematik", "Profesör");

        // Dersler (Zorunlu Dersler)
        Course cs101 = createCourse("CS101", "Programlamaya Giriş", "Temel programlama kavramları ve algoritmalar", 5, "Bilgisayar Mühendisliği");
        Course cs201 = createCourse("CS201", "Veri Yapıları", "Veri yapıları ve algoritma analizi", 5, "Bilgisayar Mühendisliği");
        Course cs301 = createCourse("CS301", "Veritabanı Sistemleri", "İlişkisel veritabanı tasarımı ve SQL", 4, "Bilgisayar Mühendisliği");
        Course ee101 = createCourse("EE101", "Elektrik Devreleri", "Temel elektrik devre analizi", 5, "Elektrik Mühendisliği");
        Course math101 = createCourse("MATH101", "Matematik I", "Kalkülüs ve analiz", 5, "Matematik");
        Course phys101 = createCourse("PHYS101", "Fizik", "Temel fizik kavramları ve mekanik", 5, "Fizik");
        Course java101 = createCourse("JAVA101", "Java Programlama", "Java ile nesne yönelimli programlama", 4, "Bilgisayar Mühendisliği");
        Course stat101 = createCourse("STAT101", "Olasılık", "Olasılık teorisi ve istatistik", 4, "Matematik");
        
        // Seçmeli Dersler
        Course sec101 = createCourse("SEC101", "Yapay Zeka (Seçmeli)", "Makine öğrenmesi ve yapay zeka temelleri", 4, "Bilgisayar Mühendisliği");
        Course sec102 = createCourse("SEC102", "Web Geliştirme (Seçmeli)", "Modern web teknolojileri ve framework'ler", 3, "Bilgisayar Mühendisliği");

        // Derslikler
        Room a101 = createRoom("A101", "A Blok", 50, "Derslik");
        Room a102 = createRoom("A102", "A Blok", 30, "Derslik");
        Room b201 = createRoom("B201", "B Blok", 40, "Laboratuvar");
        Room b202 = createRoom("B202", "B Blok", 60, "Amfi");
        Room c301 = createRoom("C301", "C Blok", 35, "Derslik");

        // Ders Bölümleri (Kontenjan: 3 öğrenci) - Her ders farklı eğitmen
        Section cs101_01 = createSection(cs101, instructor1, "CS101-01", "FALL", "2024-2025", 3);
        Section cs201_01 = createSection(cs201, instructor3, "CS201-01", "FALL", "2024-2025", 3);
        Section cs301_01 = createSection(cs301, instructor6, "CS301-01", "FALL", "2024-2025", 3);
        Section ee101_01 = createSection(ee101, instructor2, "EE101-01", "FALL", "2024-2025", 3);
        Section math101_01 = createSection(math101, instructor4, "MATH101-01", "FALL", "2024-2025", 3);
        Section phys101_01 = createSection(phys101, instructor5, "PHYS101-01", "FALL", "2024-2025", 3);
        Section java101_01 = createSection(java101, instructor7, "JAVA101-01", "FALL", "2024-2025", 3);
        Section stat101_01 = createSection(stat101, instructor8, "STAT101-01", "FALL", "2024-2025", 3);
        // Seçmeli Ders Bölümleri
        Section sec101_01 = createSection(sec101, instructor1, "SEC101-01", "FALL", "2024-2025", 3);
        Section sec102_01 = createSection(sec102, instructor7, "SEC102-01", "FALL", "2024-2025", 3);

        // Ders Programları (Her ders tek saat)
        createTimetable(cs101_01, a101, Timetable.DayOfWeek.MONDAY, "09:00", "11:00");      // Pazartesi 09-11
        createTimetable(cs201_01, b201, Timetable.DayOfWeek.MONDAY, "11:00", "13:00");      // Pazartesi 11-13
        createTimetable(cs301_01, a101, Timetable.DayOfWeek.TUESDAY, "09:00", "11:00");     // Salı 09-11
        createTimetable(ee101_01, b202, Timetable.DayOfWeek.MONDAY, "09:00", "11:00");      // Pazartesi 09-11 (CS101 ile çakışıyor!)
        createTimetable(math101_01, a102, Timetable.DayOfWeek.TUESDAY, "14:00", "16:00");   // Salı 14-16
        createTimetable(phys101_01, b202, Timetable.DayOfWeek.FRIDAY, "09:00", "11:00");    // Cuma 09-11
        createTimetable(java101_01, b201, Timetable.DayOfWeek.TUESDAY, "09:00", "11:00");   // Salı 09-11 (CS301 ile çakışıyor!)
        createTimetable(stat101_01, a102, Timetable.DayOfWeek.WEDNESDAY, "15:00", "17:00"); // Çarşamba 15-17
        // Seçmeli Dersler
        createTimetable(sec101_01, a101, Timetable.DayOfWeek.THURSDAY, "09:00", "11:00");   // Perşembe 09-11
        createTimetable(sec102_01, b201, Timetable.DayOfWeek.THURSDAY, "14:00", "16:00");   // Perşembe 14-16

        System.out.println("===========================================");
        System.out.println("Örnek veriler başarıyla yüklendi!");
        System.out.println("===========================================");
        System.out.println("Test Kullanıcıları:");
        System.out.println("  Öğrenci:  student1 / password123");
        System.out.println("  Admin:    admin / password123");
        System.out.println("===========================================");
    }

    private User createUser(String username, String password, String email, String firstName, String lastName, User.UserRole role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setRole(role);
        return userRepository.save(user);
    }

    private Course createCourse(String code, String name, String description, int credits, String department) {
        Course course = new Course();
        course.setCourseCode(code);
        course.setCourseName(name);
        course.setDescription(description);
        course.setCredits(credits);
        course.setDepartment(department);
        return courseRepository.save(course);
    }

    private Instructor createInstructor(User user, String empNumber, String department, String title) {
        Instructor instructor = new Instructor();
        instructor.setUser(user);
        instructor.setEmployeeNumber(empNumber);
        instructor.setDepartment(department);
        instructor.setTitle(title);
        return instructorRepository.save(instructor);
    }

    private Room createRoom(String number, String building, int capacity, String type) {
        Room room = new Room();
        room.setRoomNumber(number);
        room.setBuilding(building);
        room.setCapacity(capacity);
        room.setRoomType(type);
        return roomRepository.save(room);
    }

    private Section createSection(Course course, Instructor instructor, String code, String semester, String year, int quota) {
        Section section = new Section();
        section.setCourse(course);
        section.setInstructor(instructor);
        section.setSectionCode(code);
        section.setSemester(semester);
        section.setAcademicYear(year);
        section.setQuota(quota);
        section.setEnrolledCount(0);
        section.setWaitlistCount(0);
        section.setStatus(Section.SectionStatus.OPEN);
        return sectionRepository.save(section);
    }

    private void createTimetable(Section section, Room room, Timetable.DayOfWeek day, String start, String end) {
        Timetable timetable = new Timetable();
        timetable.setSection(section);
        timetable.setRoom(room);
        timetable.setDayOfWeek(day);
        timetable.setStartTime(LocalTime.parse(start));
        timetable.setEndTime(LocalTime.parse(end));
        timetableRepository.save(timetable);
    }
}

