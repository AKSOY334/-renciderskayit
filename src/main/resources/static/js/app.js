// Global variables
let currentUser = null;
let currentStudentId = null;

// ==================== INITIALIZATION ====================
document.addEventListener('DOMContentLoaded', function() {
    checkAuth();
});

// ==================== AUTH TAB SWITCH ====================
function showAuthTab(tab) {
    document.querySelectorAll('.auth-tab').forEach(t => t.classList.remove('active'));
    document.querySelectorAll('.auth-form').forEach(f => f.classList.remove('active'));
    
    if (tab === 'login') {
        document.querySelectorAll('.auth-tab')[0].classList.add('active');
        document.getElementById('loginForm').classList.add('active');
    } else {
        document.querySelectorAll('.auth-tab')[1].classList.add('active');
        document.getElementById('registerForm').classList.add('active');
    }
}

// ==================== AUTHENTICATION ====================
function checkAuth() {
    const user = localStorage.getItem('currentUser');
    
    if (user) {
        currentUser = JSON.parse(user);
        showMainSection();
    } else {
        showAuthSection();
    }
}

function showAuthSection() {
    document.getElementById('authSection').style.display = 'block';
    document.getElementById('mainSection').style.display = 'none';
    document.getElementById('userInfo').style.display = 'none';
}

async function showMainSection() {
    document.getElementById('authSection').style.display = 'none';
    document.getElementById('userInfo').style.display = 'flex';
    document.getElementById('usernameDisplay').textContent = `Hoş geldin, ${currentUser.firstName}!`;
    
    // Admin mi öğrenci mi kontrol et
    if (currentUser.role === 'ADMIN') {
        document.getElementById('mainSection').style.display = 'none';
        document.getElementById('adminSection').style.display = 'block';
        loadAdminData();
    } else {
        document.getElementById('mainSection').style.display = 'block';
        document.getElementById('adminSection').style.display = 'none';
        await loadStudentId();
        loadCourses();
        loadRegistrations();
    }
}

async function handleLogin(event) {
    event.preventDefault();
    const username = document.getElementById('loginUsername').value;
    const password = document.getElementById('loginPassword').value;
    const errorDiv = document.getElementById('loginError');
    
    try {
        const response = await fetch('/api/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });
        
        const data = await response.json();
        
        if (response.ok) {
            currentUser = {
                userId: data.userId,
                username: data.username,
                firstName: data.firstName || data.username,
                role: data.role
            };
            
            localStorage.setItem('currentUser', JSON.stringify(currentUser));
            showMainSection();
            errorDiv.style.display = 'none';
        } else {
            errorDiv.textContent = data.message || 'Kullanıcı adı veya şifre hatalı!';
            errorDiv.style.display = 'block';
        }
    } catch (error) {
        errorDiv.textContent = 'Bağlantı hatası!';
        errorDiv.style.display = 'block';
    }
}

async function handleRegister(event) {
    event.preventDefault();
    const errorDiv = document.getElementById('registerError');
    const successDiv = document.getElementById('registerSuccess');
    
    const username = document.getElementById('regUsername').value;
    const userData = {
        firstName: document.getElementById('regFirstName').value,
        lastName: document.getElementById('regLastName').value,
        email: username + '@ogrenci.edu.tr',
        username: username,
        password: document.getElementById('regPassword').value,
        role: 'STUDENT'
    };
    
    try {
        const response = await fetch('/api/auth/register', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(userData)
        });
        
        const data = await response.json();
        
        if (response.ok) {
            successDiv.textContent = '✅ Kayıt başarılı! Şimdi giriş yapabilirsiniz.';
            successDiv.style.display = 'block';
            errorDiv.style.display = 'none';
            
            // Formu temizle
            document.getElementById('registerForm').querySelector('form').reset();
            
            // 2 saniye sonra login sekmesine geç
            setTimeout(() => {
                showAuthTab('login');
                successDiv.style.display = 'none';
            }, 2000);
        } else {
            errorDiv.textContent = data.message || 'Kayıt başarısız!';
            errorDiv.style.display = 'block';
            successDiv.style.display = 'none';
        }
    } catch (error) {
        errorDiv.textContent = 'Bağlantı hatası!';
        errorDiv.style.display = 'block';
    }
}

function logout() {
    localStorage.removeItem('currentUser');
    currentUser = null;
    currentStudentId = null;
    showAuthSection();
}

// ==================== TAB NAVIGATION ====================
function showTab(tabName, clickedBtn) {
    document.querySelectorAll('.tab-content').forEach(tab => tab.classList.remove('active'));
    document.querySelectorAll('.tab-btn').forEach(btn => btn.classList.remove('active'));
    
    document.getElementById(tabName + 'Tab').classList.add('active');
    
    // Hangi butonun aktif olduğunu bul
    if (clickedBtn) {
        clickedBtn.classList.add('active');
    } else {
        // Tab adına göre butonu bul
        const buttons = document.querySelectorAll('.tab-btn');
        if (tabName === 'catalog') buttons[0].classList.add('active');
        else if (tabName === 'myRegistrations') buttons[1].classList.add('active');
        else if (tabName === 'schedule') buttons[2].classList.add('active');
    }
    
    if (tabName === 'waitlist') {
        loadWaitlist();
    } else if (tabName === 'myRegistrations') {
        loadRegistrations();
    } else if (tabName === 'schedule') {
        loadSchedule();
    } else if (tabName === 'stats') {
        loadStats();
    }
}

// ==================== STUDENT ID ====================
async function loadStudentId() {
    if (!currentUser || !currentUser.userId) return;
    
    try {
        const response = await fetch(`/api/students/user/${currentUser.userId}`);
        if (response.ok) {
            const data = await response.json();
            currentStudentId = data.studentId;
        }
    } catch (error) {
        console.error('Error loading student ID:', error);
    }
}

// ==================== COURSES ====================
async function loadCourses() {
    try {
        const response = await fetch('/api/courses');
        const courses = await response.json();
        displayCourses(courses);
    } catch (error) {
        console.error('Error loading courses:', error);
    }
}

async function displayCourses(courses) {
    const container = document.getElementById('coursesList');
    
    if (!courses || courses.length === 0) {
        container.innerHTML = '<div class="loading">Henüz ders bulunmamaktadır.</div>';
        return;
    }
    
    // Gün isimleri Türkçe
    const dayNames = {
        'MONDAY': 'Pazartesi',
        'TUESDAY': 'Salı',
        'WEDNESDAY': 'Çarşamba',
        'THURSDAY': 'Perşembe',
        'FRIDAY': 'Cuma',
        'SATURDAY': 'Cumartesi',
        'SUNDAY': 'Pazar'
    };
    
    // Her ders için section bilgisini al
    let html = '';
    for (const course of courses) {
        try {
            const sectionsResponse = await fetch(`/api/sections/course/${course.courseId}`);
            const sections = await sectionsResponse.json();
            
            let sectionInfo = 'Bölüm yok';
            let quota = 0;
            let enrolled = 0;
            let sectionId = null;
            let isFull = true;
            let scheduleHtml = '';
            
            if (sections && sections.length > 0) {
                const section = sections[0];
                sectionId = section.sectionId;
                quota = section.quota;
                enrolled = section.enrolledCount;
                isFull = enrolled >= quota;
                sectionInfo = `${enrolled}/${quota} öğrenci`;
                
                // Ders programını al
                try {
                    const timetableResponse = await fetch(`/api/timetables/section/${sectionId}`);
                    const timetables = await timetableResponse.json();
                    
                    if (timetables && timetables.length > 0) {
                        scheduleHtml = '<div class="schedule-info">📅 ';
                        scheduleHtml += timetables.map(t => 
                            `<span class="schedule-item">${dayNames[t.dayOfWeek]} ${t.startTime.substring(0,5)}-${t.endTime.substring(0,5)}</span>`
                        ).join(' | ');
                        scheduleHtml += '</div>';
                    }
                } catch (e) {
                    console.error('Timetable error:', e);
                }
            }
            
            const isElective = course.courseName.includes('Seçmeli');
            
            html += `
                <div class="course-card ${isFull ? 'full' : ''} ${isElective ? 'elective' : ''}">
                    <h3>📚 ${course.courseName}</h3>
                    ${isElective ? '<span class="elective-badge">Seçmeli</span>' : ''}
                    <div class="course-info">
                        <p><strong>Bölüm:</strong> ${course.department || 'Belirtilmedi'}</p>
                        <p><strong>AKTS:</strong> <span class="akts-badge">${course.credits} AKTS</span></p>
                        ${scheduleHtml}
                        <p class="quota-info ${isFull ? 'quota-full' : 'quota-available'}">
                            <strong>Kontenjan:</strong> ${sectionInfo}
                        </p>
                    </div>
                    ${sectionId ? `
                        <button class="btn ${isFull ? 'btn-disabled' : 'btn-success'}" 
                                onclick="registerToCourse(${sectionId}, '${course.courseName}', ${isFull})"
                                ${isFull ? 'disabled' : ''}>
                            ${isFull ? '❌ Kontenjan Dolu' : 'Kayıt Ol'}
                        </button>
                    ` : '<p class="no-section">Bölüm açılmamış</p>'}
                </div>
            `;
        } catch (error) {
            console.error('Error loading section for course:', course.courseId);
        }
    }
    
    container.innerHTML = html;
}

async function registerToCourse(sectionId, courseName, isFull) {
    if (isFull) {
        alert('❌ Kontenjan dolu! Bu derse kayıt olamazsınız.');
        return;
    }
    
    if (!currentStudentId) {
        await loadStudentId();
        if (!currentStudentId) {
            alert('Öğrenci bilgisi bulunamadı!');
            return;
        }
    }
    
    // Çakışma kontrolü yap
    const conflictResult = await checkTimeConflict(sectionId);
    if (conflictResult.hasConflict) {
        alert(`⚠️ ÇAKIŞAN DERS!\n\n"${courseName}" dersi ile "${conflictResult.conflictingCourse}" dersi aynı saatte!\n\n📅 ${conflictResult.day} ${conflictResult.time}\n\nBu derse kayıt olamazsınız.`);
        return;
    }
    
    try {
        const response = await fetch('/api/registrations/register', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ studentId: currentStudentId, sectionId: sectionId })
        });
        
        const data = await response.json();
        
        if (data.success) {
            alert(`✅ "${courseName}" dersine kayıt oldunuz!`);
            loadCourses(); // Kontenjanı güncelle
            loadRegistrations();
            // Kayıtlarım sekmesine geç
            showTab('myRegistrations');
        } else {
            if (data.code === 'ALREADY_REGISTERED') {
                alert('⚠️ Bu derse zaten kayıtlısınız!');
            } else if (data.code === 'QUOTA_FULL') {
                alert('❌ KONTENJAN DOLU!\n\nBu derste 3 kişilik kontenjan dolmuştur.\nBaşka bir ders seçiniz.');
            } else {
                alert('❌ ' + data.message);
            }
        }
    } catch (error) {
        console.error('Error:', error);
        alert('Kayıt sırasında hata oluştu!');
    }
}

// ==================== TIME CONFLICT CHECK ====================
async function checkTimeConflict(newSectionId) {
    const dayNames = {
        'MONDAY': 'Pazartesi',
        'TUESDAY': 'Salı',
        'WEDNESDAY': 'Çarşamba',
        'THURSDAY': 'Perşembe',
        'FRIDAY': 'Cuma',
        'SATURDAY': 'Cumartesi',
        'SUNDAY': 'Pazar'
    };
    
    try {
        // Yeni dersin saatini al
        const newTimetableRes = await fetch(`/api/timetables/section/${newSectionId}`);
        const newTimetables = await newTimetableRes.json();
        
        if (!newTimetables || newTimetables.length === 0) {
            return { hasConflict: false };
        }
        
        // Öğrencinin mevcut kayıtlarını al
        const registrationsRes = await fetch(`/api/registrations/student/${currentStudentId}`);
        const registrations = await registrationsRes.json();
        
        // Sadece aktif kayıtları kontrol et
        const activeRegs = registrations.filter(r => r.status === 'REGISTERED');
        
        for (const reg of activeRegs) {
            const existingTimetableRes = await fetch(`/api/timetables/section/${reg.section.sectionId}`);
            const existingTimetables = await existingTimetableRes.json();
            
            for (const newTime of newTimetables) {
                for (const existingTime of existingTimetables) {
                    // Aynı gün mü?
                    if (newTime.dayOfWeek === existingTime.dayOfWeek) {
                        // Saat çakışması kontrolü
                        const newStart = newTime.startTime;
                        const newEnd = newTime.endTime;
                        const existStart = existingTime.startTime;
                        const existEnd = existingTime.endTime;
                        
                        // Çakışma: (newStart < existEnd) && (newEnd > existStart)
                        if (newStart < existEnd && newEnd > existStart) {
                            return {
                                hasConflict: true,
                                conflictingCourse: reg.section.course.courseName,
                                day: dayNames[newTime.dayOfWeek],
                                time: `${newStart.substring(0,5)}-${newEnd.substring(0,5)}`
                            };
                        }
                    }
                }
            }
        }
        
        return { hasConflict: false };
    } catch (error) {
        console.error('Conflict check error:', error);
        return { hasConflict: false };
    }
}

// ==================== WAITLIST ====================
async function loadWaitlist() {
    if (!currentStudentId) {
        await loadStudentId();
        if (!currentStudentId) return;
    }
    
    try {
        const response = await fetch(`/api/registrations/student/${currentStudentId}`);
        const registrations = await response.json();
        displayWaitlist(registrations);
    } catch (error) {
        console.error('Error loading waitlist:', error);
    }
}

function displayWaitlist(registrations) {
    const container = document.getElementById('waitlistList');
    const pendingRegs = registrations.filter(r => r.status === 'PENDING');
    
    if (pendingRegs.length === 0) {
        container.innerHTML = '<div class="empty-message">🎉 Bekleyen kayıt talebiniz bulunmamaktadır.</div>';
        return;
    }
    
    container.innerHTML = pendingRegs.map(reg => {
        const course = reg.section.course;
        return `
            <div class="registration-card pending">
                <div class="info">
                    <h3>📚 ${course.courseName}</h3>
                    <p><strong>Bölüm:</strong> ${course.department || 'Belirtilmedi'}</p>
                    <p><strong>Kredi:</strong> ${course.credits}</p>
                    <span class="status pending">⏳ Onay Bekliyor</span>
                </div>
            </div>
        `;
    }).join('');
}

// ==================== REGISTRATIONS ====================
async function loadRegistrations() {
    if (!currentStudentId) {
        await loadStudentId();
        if (!currentStudentId) return;
    }
    
    try {
        const response = await fetch(`/api/registrations/student/${currentStudentId}`);
        const registrations = await response.json();
        displayRegistrations(registrations);
    } catch (error) {
        console.error('Error loading registrations:', error);
    }
}

function displayRegistrations(registrations) {
    const container = document.getElementById('registrationsList');
    // PENDING ve REGISTERED olanları göster
    const allRegs = registrations.filter(r => r.status === 'REGISTERED' || r.status === 'PENDING');
    
    // AKTS hesapla (PENDING ve REGISTERED dahil)
    const totalAkts = allRegs.reduce((sum, reg) => sum + (reg.section.course.credits || 0), 0);
    const targetAkts = 30;
    const percentage = Math.min((totalAkts / targetAkts) * 100, 100);
    
    // AKTS göstergesini güncelle
    document.getElementById('aktsText').textContent = `${totalAkts} / ${targetAkts} AKTS`;
    document.getElementById('aktsProgress').style.width = `${percentage}%`;
    
    const messageDiv = document.getElementById('aktsMessage');
    if (totalAkts >= targetAkts) {
        messageDiv.innerHTML = '🎉 <strong>Tebrikler!</strong> 30 AKTS hedefine ulaştınız!';
        messageDiv.className = 'akts-message success';
    } else {
        const remaining = targetAkts - totalAkts;
        messageDiv.innerHTML = `⚠️ ${remaining} AKTS daha almanız gerekiyor.`;
        messageDiv.className = 'akts-message warning';
    }
    
    if (allRegs.length === 0) {
        container.innerHTML = '<div class="empty-message">Henüz ders kaydınız bulunmamaktadır.</div>';
        return;
    }
    
    container.innerHTML = allRegs.map(reg => {
        const course = reg.section.course;
        const isPending = reg.status === 'PENDING';
        
        return `
            <div class="registration-card ${isPending ? 'pending' : 'approved'}">
                <div class="info">
                    <h3>📚 ${course.courseName}</h3>
                    <p><strong>Bölüm:</strong> ${course.department || 'Belirtilmedi'}</p>
                    <p><strong>AKTS:</strong> <span class="akts-badge">${course.credits} AKTS</span></p>
                    <span class="status ${isPending ? 'pending' : 'registered'}">
                        ${isPending ? '⏳ Onay Bekliyor' : '✅ Onaylandı'}
                    </span>
                </div>
            </div>
        `;
    }).join('');
}

async function approveRegistration(registrationId, courseName) {
    try {
        const response = await fetch('/api/registrations/approve', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ registrationId: registrationId })
        });
        
        const data = await response.json();
        
        if (data.success) {
            alert(`✅ "${courseName}" dersi onaylandı!`);
            loadCourses();
            loadRegistrations();
        } else {
            alert('❌ ' + data.message);
        }
    } catch (error) {
        console.error('Error:', error);
        alert('Onaylama sırasında hata oluştu!');
    }
}

async function dropRegistration(sectionId, courseName) {
    if (!confirm(`"${courseName}" dersinden kaydınızı silmek istediğinize emin misiniz?`)) {
        return;
    }
    
    try {
        const response = await fetch('/api/registrations/drop', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ studentId: currentStudentId, sectionId: sectionId })
        });
        
        const data = await response.json();
        
        if (data.success) {
            alert('✅ Kayıt iptal edildi.');
            loadCourses();
            loadRegistrations();
        } else {
            alert('❌ ' + data.message);
        }
    } catch (error) {
        console.error('Error:', error);
        alert('Kayıt iptali sırasında hata oluştu!');
    }
}

// ==================== SCHEDULE ====================
async function loadSchedule() {
    if (!currentStudentId) {
        await loadStudentId();
        if (!currentStudentId) return;
    }
    
    const dayNames = {
        'MONDAY': 'Pazartesi',
        'TUESDAY': 'Salı',
        'WEDNESDAY': 'Çarşamba',
        'THURSDAY': 'Perşembe',
        'FRIDAY': 'Cuma'
    };
    
    const dayIndex = {
        'MONDAY': 0,
        'TUESDAY': 1,
        'WEDNESDAY': 2,
        'THURSDAY': 3,
        'FRIDAY': 4
    };
    
    // Saat dilimleri
    const timeSlots = [
        '09:00-11:00',
        '11:00-13:00',
        '13:00-15:00',
        '14:00-16:00',
        '15:00-17:00'
    ];
    
    try {
        // Öğrencinin kayıtlarını al
        const registrationsRes = await fetch(`/api/registrations/student/${currentStudentId}`);
        const registrations = await registrationsRes.json();
        const activeRegs = registrations.filter(r => r.status === 'REGISTERED');
        
        // Haftalık program matrisi oluştur
        const schedule = {};
        timeSlots.forEach(slot => {
            schedule[slot] = ['', '', '', '', ''];
        });
        
        // Her kayıtlı ders için timetable bilgisini al
        for (const reg of activeRegs) {
            try {
                const timetableRes = await fetch(`/api/timetables/section/${reg.section.sectionId}`);
                const timetables = await timetableRes.json();
                
                for (const tt of timetables) {
                    const day = dayIndex[tt.dayOfWeek];
                    const timeSlot = `${tt.startTime.substring(0,5)}-${tt.endTime.substring(0,5)}`;
                    
                    // Saat dilimi varsa ekle
                    if (schedule[timeSlot] !== undefined && day !== undefined) {
                        schedule[timeSlot][day] = reg.section.course.courseName;
                    }
                }
            } catch (e) {
                console.error('Timetable error:', e);
            }
        }
        
        // Tabloyu oluştur
        const tbody = document.getElementById('scheduleBody');
        let html = '';
        
        for (const slot of timeSlots) {
            html += '<tr>';
            html += `<td class="time-cell">${slot}</td>`;
            
            for (let i = 0; i < 5; i++) {
                const courseName = schedule[slot][i];
                if (courseName) {
                    html += `<td class="course-cell filled">${courseName}</td>`;
                } else {
                    html += '<td class="course-cell empty">-</td>';
                }
            }
            
            html += '</tr>';
        }
        
        tbody.innerHTML = html;
        
    } catch (error) {
        console.error('Error loading schedule:', error);
    }
}

// ==================== STATS ====================
async function loadStats() {
    try {
        const response = await fetch('/api/stats');
        const stats = await response.json();
        
        const container = document.getElementById('statsContainer');
        container.innerHTML = `
            <div class="stat-card clickable" onclick="showDetails('students')">
                <div class="stat-icon">👨‍🎓</div>
                <div class="stat-info">
                    <div class="stat-number">${stats.totalStudents}</div>
                    <div class="stat-label">Toplam Öğrenci</div>
                </div>
                <div class="stat-hint">Tıkla → İsimleri gör</div>
            </div>
            <div class="stat-card clickable" onclick="showDetails('instructors')">
                <div class="stat-icon">👨‍🏫</div>
                <div class="stat-info">
                    <div class="stat-number">${stats.totalInstructors}</div>
                    <div class="stat-label">Toplam Eğitmen</div>
                </div>
                <div class="stat-hint">Tıkla → İsimleri gör</div>
            </div>
            <div class="stat-card clickable" onclick="showDetails('courses')">
                <div class="stat-icon">📚</div>
                <div class="stat-info">
                    <div class="stat-number">${stats.totalCourses}</div>
                    <div class="stat-label">Toplam Ders</div>
                </div>
                <div class="stat-hint">Tıkla → İsimleri gör</div>
            </div>
            <div class="stat-card clickable" onclick="showDetails('registrations')">
                <div class="stat-icon">📝</div>
                <div class="stat-info">
                    <div class="stat-number">${stats.totalRegistrations}</div>
                    <div class="stat-label">Toplam Kayıt</div>
                </div>
                <div class="stat-hint">Tıkla → İsimleri gör</div>
            </div>
        `;
    } catch (error) {
        console.error('Error loading stats:', error);
    }
}

async function showDetails(type) {
    const titles = {
        'students': '👨‍🎓 Öğrenci Listesi',
        'instructors': '👨‍🏫 Eğitmen Listesi',
        'courses': '📚 Ders Listesi',
        'registrations': '📝 Kayıt Listesi'
    };
    
    try {
        const response = await fetch(`/api/stats/${type}`);
        const data = await response.json();
        
        let listHtml = '';
        
        if (type === 'students') {
            listHtml = data.map(s => `<li><strong>${s.name}</strong> - ${s.department}</li>`).join('');
        } else if (type === 'instructors') {
            listHtml = data.map(i => `<li><strong>${i.name}</strong> (${i.title}) - ${i.department}</li>`).join('');
        } else if (type === 'courses') {
            listHtml = data.map(c => `<li><strong>${c.name}</strong> - ${c.department}</li>`).join('');
        } else if (type === 'registrations') {
            listHtml = data.map(r => `<li><strong>${r.student}</strong> → ${r.course}</li>`).join('');
        }
        
        if (data.length === 0) {
            listHtml = '<li>Henüz kayıt yok</li>';
        }
        
        // Modal göster
        const modal = document.createElement('div');
        modal.className = 'modal-overlay';
        modal.innerHTML = `
            <div class="modal-content">
                <div class="modal-header">
                    <h3>${titles[type]}</h3>
                    <button class="modal-close" onclick="this.parentElement.parentElement.parentElement.remove()">✕</button>
                </div>
                <ul class="modal-list">
                    ${listHtml}
                </ul>
            </div>
        `;
        document.body.appendChild(modal);
        
    } catch (error) {
        console.error('Error loading details:', error);
    }
}

// ==================== ADMIN ====================
async function loadAdminData() {
    try {
        // İstatistikleri yükle
        const statsResponse = await fetch('/api/stats');
        const stats = await statsResponse.json();
        
        const statsContainer = document.getElementById('adminStats');
        statsContainer.innerHTML = `
            <div class="admin-stat-card">
                <span class="admin-stat-icon">👨‍🎓</span>
                <span class="admin-stat-number">${stats.totalStudents}</span>
                <span class="admin-stat-label">Öğrenci</span>
            </div>
            <div class="admin-stat-card">
                <span class="admin-stat-icon">👨‍🏫</span>
                <span class="admin-stat-number">${stats.totalInstructors}</span>
                <span class="admin-stat-label">Eğitmen</span>
            </div>
            <div class="admin-stat-card">
                <span class="admin-stat-icon">📚</span>
                <span class="admin-stat-number">${stats.totalCourses}</span>
                <span class="admin-stat-label">Ders</span>
            </div>
            <div class="admin-stat-card">
                <span class="admin-stat-icon">📝</span>
                <span class="admin-stat-number">${stats.totalRegistrations}</span>
                <span class="admin-stat-label">Kayıt</span>
            </div>
        `;
        
        // Tüm kayıtları yükle
        const registrationsResponse = await fetch('/api/stats/admin/all-registrations');
        const registrations = await registrationsResponse.json();
        
        const tbody = document.getElementById('adminRegistrationsBody');
        
        if (registrations.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="empty-cell">🎉 Onay bekleyen kayıt bulunmamaktadır.</td></tr>';
            return;
        }
        
        tbody.innerHTML = registrations.map(reg => {
            return `
                <tr>
                    <td><strong>${reg.studentName}</strong></td>
                    <td>${reg.courseName}</td>
                    <td>${reg.department}</td>
                    <td>${reg.registrationDate ? reg.registrationDate.substring(0, 10) : '-'}</td>
                    <td>
                        <button class="btn btn-success btn-sm" onclick="adminApprove(${reg.registrationId})">✓ Onayla</button>
                    </td>
                </tr>
            `;
        }).join('');
        
    } catch (error) {
        console.error('Error loading admin data:', error);
    }
}

async function adminApprove(registrationId) {
    try {
        const response = await fetch('/api/registrations/approve', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ registrationId: registrationId })
        });
        
        const data = await response.json();
        
        if (data.success) {
            alert('✅ Kayıt onaylandı!');
            loadAdminData(); // Tabloyu yenile
        } else {
            alert('❌ ' + data.message);
        }
    } catch (error) {
        console.error('Error:', error);
        alert('Onaylama sırasında hata oluştu!');
    }
}
