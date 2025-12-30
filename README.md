# Akıllı Üniversite Ders Kayıt ve Ders Programı Sistemi

Modern bir üniversite ders kayıt sistemi. Öğrencilerin ders kaydı yapmasına, ders programlarını görüntülemesine ve bekleme listesi yönetimine olanak sağlar.

## 🎯 Özellikler

- **Kullanıcı Yönetimi**: Öğrenci ve öğretim üyesi hesapları
- **Ders Kataloğu**: Tüm derslerin listelenmesi ve detaylı bilgileri
- **Otomatik Ders Programı**: Ders saatlerinin otomatik oluşturulması
- **Çakışma Kontrolü**: Zaman ve önkoşul çakışma kontrolü
- **Kontenjan Yönetimi**: Otomatik kontenjan takibi
- **Bekleme Listesi**: Kontenjan dolduğunda otomatik bekleme listesi yönetimi
- **Güvenli Kimlik Doğrulama**: JWT tabanlı güvenlik

## 🛠️ Teknolojiler

- **Backend**: Java 17, Spring Boot 3.2.0
- **Database**: MySQL / PostgreSQL
- **Mimari**: DAO - Service - Controller
- **Frontend**: HTML5, CSS3, JavaScript (Vanilla)
- **Güvenlik**: Spring Security, JWT
- **ORM**: Spring Data JPA / Hibernate

## 📋 Gereksinimler

- Java 17 veya üzeri
- Maven 3.6+
- MySQL 8.0+ veya PostgreSQL 12+
- Modern web tarayıcısı

## 🚀 Kurulum

### 1. Veritabanı Kurulumu

MySQL veritabanını oluşturun ve şemayı import edin:

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/triggers.sql
mysql -u root -p < database/procedures.sql
mysql -u root -p < database/sample_data.sql
```

### 2. Uygulama Yapılandırması

`src/main/resources/application.properties` dosyasında veritabanı bağlantı bilgilerini güncelleyin:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/university_db
spring.datasource.username=root
spring.datasource.password=your_password
```

### 3. Projeyi Derleme ve Çalıştırma

```bash
# Projeyi derle
mvn clean install

# Uygulamayı çalıştır
mvn spring-boot:run
```

Uygulama `http://localhost:8080` adresinde çalışacaktır.

## 📁 Proje Yapısı

```
gece0505/
├── src/
│   ├── main/
│   │   ├── java/com/university/courseregistration/
│   │   │   ├── config/          # Yapılandırma sınıfları
│   │   │   ├── controller/      # REST Controller'lar
│   │   │   ├── dao/             # Repository interface'leri
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── model/           # Entity sınıfları
│   │   │   ├── service/         # İş mantığı servisleri
│   │   │   └── util/            # Yardımcı sınıflar
│   │   └── resources/
│   │       ├── static/          # Frontend dosyaları
│   │       └── application.properties
├── database/
│   ├── schema.sql              # Veritabanı şeması
│   ├── triggers.sql            # Trigger'lar
│   ├── procedures.sql          # Stored procedure'lar
│   └── sample_data.sql         # Örnek veriler
└── pom.xml                     # Maven yapılandırması
```

## 🔐 Varsayılan Kullanıcılar

Örnek veriler ile birlikte şu kullanıcılar oluşturulur:

- **Admin**: `admin` / `password123`
- **Öğrenci 1**: `student1` / `password123`
- **Öğrenci 2**: `student2` / `password123`
- **Öğretim Üyesi 1**: `instructor1` / `password123`

## 📡 API Endpoints

### Kimlik Doğrulama
- `POST /api/auth/login` - Giriş yap
- `POST /api/auth/register` - Kayıt ol

### Dersler
- `GET /api/courses` - Tüm dersleri listele
- `GET /api/courses/{id}` - Ders detayı
- `POST /api/courses` - Yeni ders oluştur
- `PUT /api/courses/{id}` - Ders güncelle
- `DELETE /api/courses/{id}` - Ders sil

### Bölümler
- `GET /api/sections` - Tüm bölümleri listele
- `GET /api/sections/course/{courseId}` - Derse ait bölümler
- `POST /api/sections` - Yeni bölüm oluştur

### Kayıtlar
- `POST /api/registrations/register` - Ders kaydı yap
- `POST /api/registrations/drop` - Ders kaydını iptal et
- `GET /api/registrations/student/{studentId}` - Öğrenci kayıtları

## 🎨 Kullanım

1. Tarayıcıda `http://localhost:8080` adresine gidin
2. Varsayılan kullanıcılardan biri ile giriş yapın
3. Dersler sekmesinden dersleri görüntüleyin
4. Bir derse tıklayarak bölümlerini ve kontenjan durumunu görün
5. "Kayıt Ol" butonuna tıklayarak ders kaydı yapın
6. "Kayıtlarım" sekmesinden kayıt olduğunuz dersleri görüntüleyin
7. "Ders Programı" sekmesinden haftalık programınızı görüntüleyin

## 🔧 Özellikler ve İş Mantığı

### Çakışma Kontrolü
- Sistem, öğrencinin mevcut dersleri ile yeni kayıt olmak istediği dersin saatlerini karşılaştırır
- Aynı gün ve saatte çakışan dersler tespit edilir
- Çakışma varsa kayıt yapılamaz

### Bekleme Listesi
- Kontenjan dolduğunda öğrenciler otomatik olarak bekleme listesine eklenir
- Bir öğrenci ders kaydını iptal ettiğinde, bekleme listesindeki ilk öğrenci otomatik olarak kaydedilir

### Önkoşul Kontrolü
- Sistem, ders önkoşullarını kontrol eder
- Önkoşul karşılanmamışsa kayıt yapılamaz

## 📊 Veritabanı Şeması

Sistem şu ana tabloları içerir:
- `users` - Kullanıcılar
- `students` - Öğrenciler
- `instructors` - Öğretim Üyeleri
- `courses` - Dersler
- `sections` - Ders Bölümleri
- `timetables` - Ders Programları
- `rooms` - Derslikler
- `student_registrations` - Öğrenci Kayıtları
- `waitlists` - Bekleme Listeleri

## 🐛 Sorun Giderme

### Veritabanı Bağlantı Hatası
- MySQL servisinin çalıştığından emin olun
- `application.properties` dosyasındaki bağlantı bilgilerini kontrol edin

### Port Kullanımda Hatası
- `application.properties` dosyasında `server.port` değerini değiştirin

## 📝 Lisans

Bu proje eğitim amaçlı geliştirilmiştir.

## 👥 Geliştirici

Akıllı Üniversite Ders Kayıt Sistemi - 2024

