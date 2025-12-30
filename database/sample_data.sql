-- Örnek Veriler (Test için)

USE university_db;

-- Örnek Kullanıcılar
INSERT INTO users (username, password, email, first_name, last_name, role) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8p6w2', 'admin@university.edu', 'Admin', 'User', 'ADMIN'),
('student1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8p6w2', 'student1@university.edu', 'Ahmet', 'Yılmaz', 'STUDENT'),
('student2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8p6w2', 'student2@university.edu', 'Ayşe', 'Demir', 'STUDENT'),
('instructor1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8p6w2', 'instructor1@university.edu', 'Prof. Dr. Mehmet', 'Kaya', 'INSTRUCTOR'),
('instructor2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8p6w2', 'instructor2@university.edu', 'Doç. Dr. Fatma', 'Şahin', 'INSTRUCTOR');

-- Öğrenciler (password: password123)
INSERT INTO students (user_id, student_number, department, grade, gpa) VALUES
(2, '2021001', 'Bilgisayar Mühendisliği', 3, 3.45),
(3, '2021002', 'Elektrik Mühendisliği', 2, 3.20);

-- Öğretim Üyeleri
INSERT INTO instructors (user_id, employee_number, department, title) VALUES
(4, 'INS001', 'Bilgisayar Mühendisliği', 'Profesör'),
(5, 'INS002', 'Elektrik Mühendisliği', 'Doçent');

-- Dersler
INSERT INTO courses (course_code, course_name, description, credits, department) VALUES
('CS101', 'Programlamaya Giriş', 'Temel programlama kavramları ve algoritmalar', 4, 'Bilgisayar Mühendisliği'),
('CS201', 'Veri Yapıları', 'Veri yapıları ve algoritma analizi', 4, 'Bilgisayar Mühendisliği'),
('CS301', 'Veritabanı Sistemleri', 'İlişkisel veritabanı tasarımı ve SQL', 3, 'Bilgisayar Mühendisliği'),
('EE101', 'Elektrik Devreleri', 'Temel elektrik devre analizi', 4, 'Elektrik Mühendisliği'),
('MATH101', 'Matematik I', 'Kalkülüs ve analiz', 4, 'Matematik');

-- Önkoşullar
INSERT INTO course_prerequisites (course_id, prerequisite_course_id) VALUES
(2, 1), -- Veri Yapıları için Programlamaya Giriş gerekli
(3, 2); -- Veritabanı Sistemleri için Veri Yapıları gerekli

-- Derslikler
INSERT INTO rooms (room_number, building, capacity, room_type) VALUES
('A101', 'A Blok', 50, 'Derslik'),
('A102', 'A Blok', 30, 'Derslik'),
('B201', 'B Blok', 40, 'Laboratuvar'),
('B202', 'B Blok', 60, 'Amfi'),
('C301', 'C Blok', 35, 'Derslik');

-- Ders Bölümleri
INSERT INTO sections (course_id, instructor_id, section_code, semester, academic_year, quota, enrolled_count) VALUES
(1, 4, 'CS101-01', 'FALL', '2024-2025', 30, 0),
(1, 4, 'CS101-02', 'FALL', '2024-2025', 30, 0),
(2, 4, 'CS201-01', 'FALL', '2024-2025', 25, 0),
(3, 4, 'CS301-01', 'FALL', '2024-2025', 20, 0),
(4, 5, 'EE101-01', 'FALL', '2024-2025', 40, 0);

-- Ders Programları
INSERT INTO timetables (section_id, room_id, day_of_week, start_time, end_time) VALUES
(1, 1, 'MONDAY', '09:00:00', '11:00:00'),
(1, 1, 'WEDNESDAY', '09:00:00', '11:00:00'),
(2, 2, 'TUESDAY', '14:00:00', '16:00:00'),
(2, 2, 'THURSDAY', '14:00:00', '16:00:00'),
(3, 3, 'MONDAY', '11:00:00', '13:00:00'),
(3, 3, 'WEDNESDAY', '11:00:00', '13:00:00'),
(4, 1, 'TUESDAY', '09:00:00', '11:00:00'),
(4, 1, 'THURSDAY', '09:00:00', '11:00:00'),
(5, 4, 'MONDAY', '14:00:00', '16:00:00'),
(5, 4, 'WEDNESDAY', '14:00:00', '16:00:00');

