-- Trigger'lar: Otomatik kontenjan ve bekleme listesi yönetimi

DELIMITER $$

-- Öğrenci kayıt olduğunda kontenjanı güncelle
CREATE TRIGGER IF NOT EXISTS update_enrolled_count_on_registration
AFTER INSERT ON student_registrations
FOR EACH ROW
BEGIN
    IF NEW.status = 'REGISTERED' THEN
        UPDATE sections 
        SET enrolled_count = enrolled_count + 1 
        WHERE section_id = NEW.section_id;
    END IF;
END$$

-- Öğrenci kaydını iptal ettiğinde kontenjanı güncelle
CREATE TRIGGER IF NOT EXISTS update_enrolled_count_on_drop
AFTER UPDATE ON student_registrations
FOR EACH ROW
BEGIN
    IF OLD.status = 'REGISTERED' AND NEW.status = 'DROPPED' THEN
        UPDATE sections 
        SET enrolled_count = enrolled_count - 1 
        WHERE section_id = NEW.section_id;
    END IF;
END$$

-- Bekleme listesine eklendiğinde sayacı güncelle
CREATE TRIGGER IF NOT EXISTS update_waitlist_count_on_add
AFTER INSERT ON waitlists
FOR EACH ROW
BEGIN
    UPDATE sections 
    SET waitlist_count = waitlist_count + 1 
    WHERE section_id = NEW.section_id;
END$$

-- Bekleme listesinden çıkarıldığında sayacı güncelle
CREATE TRIGGER IF NOT EXISTS update_waitlist_count_on_remove
AFTER DELETE ON waitlists
FOR EACH ROW
BEGIN
    UPDATE sections 
    SET waitlist_count = waitlist_count - 1 
    WHERE section_id = OLD.section_id;
END$$

-- Kontenjan dolduğunda bölümü kapat
CREATE TRIGGER IF NOT EXISTS close_section_when_full
AFTER UPDATE ON sections
FOR EACH ROW
BEGIN
    IF NEW.enrolled_count >= NEW.quota AND NEW.status = 'OPEN' THEN
        UPDATE sections 
        SET status = 'CLOSED' 
        WHERE section_id = NEW.section_id;
    END IF;
END$$

DELIMITER ;

