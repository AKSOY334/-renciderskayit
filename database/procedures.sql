-- Stored Procedures: İş mantığı için yardımcı prosedürler

DELIMITER $$

-- Öğrencinin ders kaydını yap (çakışma kontrolü ile)
CREATE PROCEDURE IF NOT EXISTS RegisterStudentToSection(
    IN p_student_id INT,
    IN p_section_id INT,
    OUT p_result VARCHAR(100)
)
BEGIN
    DECLARE v_quota INT;
    DECLARE v_enrolled INT;
    DECLARE v_has_conflict INT DEFAULT 0;
    DECLARE v_prerequisite_met INT DEFAULT 1;
    DECLARE v_already_registered INT DEFAULT 0;
    
    -- Kontrol: Öğrenci zaten kayıtlı mı?
    SELECT COUNT(*) INTO v_already_registered
    FROM student_registrations
    WHERE student_id = p_student_id AND section_id = p_section_id
    AND status IN ('REGISTERED', 'WAITLISTED');
    
    IF v_already_registered > 0 THEN
        SET p_result = 'ALREADY_REGISTERED';
    ELSE
        -- Kontenjan kontrolü
        SELECT quota, enrolled_count INTO v_quota, v_enrolled
        FROM sections
        WHERE section_id = p_section_id;
        
        -- Zaman çakışması kontrolü
        SELECT COUNT(*) INTO v_has_conflict
        FROM student_registrations sr
        JOIN sections s ON sr.section_id = s.section_id
        JOIN timetables t1 ON s.section_id = t1.section_id
        JOIN timetables t2 ON t2.section_id = p_section_id
        WHERE sr.student_id = p_student_id
        AND sr.status = 'REGISTERED'
        AND t1.day_of_week = t2.day_of_week
        AND (
            (t1.start_time <= t2.start_time AND t1.end_time > t2.start_time) OR
            (t1.start_time < t2.end_time AND t1.end_time >= t2.end_time) OR
            (t1.start_time >= t2.start_time AND t1.end_time <= t2.end_time)
        );
        
        -- Önkoşul kontrolü (basitleştirilmiş)
        -- Burada daha detaylı kontrol yapılabilir
        
        IF v_has_conflict > 0 THEN
            SET p_result = 'TIME_CONFLICT';
        ELSEIF v_enrolled >= v_quota THEN
            -- Bekleme listesine ekle
            INSERT INTO waitlists (student_id, section_id, position)
            VALUES (p_student_id, p_section_id, 
                (SELECT COALESCE(MAX(position), 0) + 1 FROM waitlists w WHERE w.section_id = p_section_id));
            
            INSERT INTO student_registrations (student_id, section_id, status)
            VALUES (p_student_id, p_section_id, 'WAITLISTED');
            
            SET p_result = 'WAITLISTED';
        ELSE
            -- Normal kayıt
            INSERT INTO student_registrations (student_id, section_id, status)
            VALUES (p_student_id, p_section_id, 'REGISTERED');
            
            SET p_result = 'SUCCESS';
        END IF;
    END IF;
END$$

-- Öğrencinin ders kaydını iptal et
CREATE PROCEDURE IF NOT EXISTS DropStudentFromSection(
    IN p_student_id INT,
    IN p_section_id INT,
    OUT p_result VARCHAR(100)
)
BEGIN
    DECLARE v_status VARCHAR(20);
    DECLARE v_waitlist_position INT;
    DECLARE v_next_student_id INT;
    
    -- Mevcut kayıt durumunu kontrol et
    SELECT status INTO v_status
    FROM student_registrations
    WHERE student_id = p_student_id AND section_id = p_section_id;
    
    IF v_status IS NULL THEN
        SET p_result = 'NOT_REGISTERED';
    ELSE
        -- Kaydı iptal et
        UPDATE student_registrations
        SET status = 'DROPPED'
        WHERE student_id = p_student_id AND section_id = p_section_id;
        
        -- Eğer bekleme listesindeyse, listeden çıkar
        IF v_status = 'WAITLISTED' THEN
            DELETE FROM waitlists
            WHERE student_id = p_student_id AND section_id = p_section_id;
        END IF;
        
        -- Eğer normal kayıtlıysa ve bekleme listesi varsa, ilk öğrenciyi kaydet
        IF v_status = 'REGISTERED' THEN
            SELECT student_id INTO v_next_student_id
            FROM waitlists
            WHERE section_id = p_section_id
            ORDER BY position ASC
            LIMIT 1;
            
            IF v_next_student_id IS NOT NULL THEN
                -- Bekleme listesindeki ilk öğrenciyi kaydet
                UPDATE student_registrations
                SET status = 'REGISTERED'
                WHERE student_id = v_next_student_id AND section_id = p_section_id;
                
                DELETE FROM waitlists
                WHERE student_id = v_next_student_id AND section_id = p_section_id;
            END IF;
        END IF;
        
        SET p_result = 'SUCCESS';
    END IF;
END$$

DELIMITER ;

