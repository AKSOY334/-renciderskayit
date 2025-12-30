# 🚀 Uygulamayı Çalıştırma Rehberi

## Yöntem 1: IntelliJ IDEA ile (En Kolay)

### Adımlar:

1. **Projeyi IntelliJ IDEA'ya açın**
   - File → Open → `gece0505` klasörünü seçin
   - IntelliJ otomatik olarak Maven projesini tanıyacak

2. **Maven bağımlılıklarını indirin**
   - Sağ üstte "Maven" sekmesine tıklayın
   - Veya: View → Tool Windows → Maven
   - `gece0505` → Lifecycle → `install` çift tıklayın
   - Bağımlılıklar indirilecek (ilk seferde 1-2 dakika sürebilir)

3. **Ana sınıfı bulun**
   - Sol tarafta proje yapısında:
   - `src/main/java/com/university/courseregistration/CourseRegistrationApplication.java`
   - Dosyayı açın

4. **Uygulamayı çalıştırın**
   - `CourseRegistrationApplication.java` dosyasına sağ tıklayın
   - "Run 'CourseRegistrationApplication'" seçin
   - Veya: Dosyanın yanındaki yeşil ▶️ butonuna tıklayın
   - Veya: `Shift + F10` tuşlarına basın

5. **Uygulama başladı mı kontrol edin**
   - Alt kısımda "Run" sekmesinde logları göreceksiniz
   - Şu mesajı görmelisiniz: `Started CourseRegistrationApplication`
   - Port 8080'de çalışıyor olmalı

6. **Tarayıcıda açın**
   - `http://localhost:8080` adresine gidin
   - Giriş sayfası görünecek

---

## Yöntem 2: Eclipse ile

1. **Projeyi Eclipse'e import edin**
   - File → Import → Maven → Existing Maven Projects
   - `gece0505` klasörünü seçin
   - Finish

2. **Maven bağımlılıklarını indirin**
   - Projeye sağ tıklayın → Maven → Update Project
   - "Force Update of Snapshots/Releases" işaretleyin
   - OK

3. **Ana sınıfı bulun**
   - `src/main/java/com/university/courseregistration/CourseRegistrationApplication.java`

4. **Uygulamayı çalıştırın**
   - Dosyaya sağ tıklayın → Run As → Java Application
   - Veya: Dosyayı açıp yeşil ▶️ butonuna tıklayın

5. **Tarayıcıda açın**
   - `http://localhost:8080`

---

## Yöntem 3: VS Code ile

1. **Java Extension Pack yükleyin**
   - Extensions → "Java Extension Pack" ara ve yükle

2. **Projeyi açın**
   - File → Open Folder → `gece0505` klasörünü seçin

3. **Maven bağımlılıklarını indirin**
   - Terminal açın (Ctrl + `)
   - `mvn clean install` komutunu çalıştırın (Maven yüklüyse)

4. **Ana sınıfı bulun**
   - `CourseRegistrationApplication.java` dosyasını açın

5. **Çalıştırın**
   - Dosyanın üstünde "Run" butonuna tıklayın
   - Veya: F5 tuşuna basın

---

## Yöntem 4: Komut Satırından (Maven yüklüyse)

```bash
# Proje klasörüne gidin
cd C:\Users\aksoy\Desktop\gece0505

# Maven ile çalıştırın
mvn spring-boot:run
```

---

## ✅ Uygulama Başladı mı Kontrol

Başarılı olduysa şu mesajları göreceksiniz:
```
Started CourseRegistrationApplication in X.XXX seconds
Tomcat started on port(s): 8080 (http)
```

---

## 🌐 Tarayıcıda Test

1. `http://localhost:8080` adresine gidin
2. Giriş sayfası görünecek
3. Test kullanıcıları:
   - **Kullanıcı Adı:** `student1`
   - **Şifre:** `password123`

---

## ❌ Sorun Giderme

### Port 8080 kullanımda hatası
`src/main/resources/application.properties` dosyasında:
```properties
server.port=8081
```
değiştirin ve tekrar çalıştırın. Sonra `http://localhost:8081` adresine gidin.

### Java sürümü hatası
Java 17 veya üzeri gerekli:
```bash
java -version
```
Java 17 yoksa yükleyin: https://adoptium.net/

### Maven bağımlılıkları indirilemiyor
- İnternet bağlantınızı kontrol edin
- IDE'nin Maven ayarlarını kontrol edin
- Proxy kullanıyorsanız Maven ayarlarını yapılandırın

### H2 veritabanı hatası
H2 otomatik çalışır, ekstra bir şey yapmanıza gerek yok. Eğer hata alırsanız `pom.xml` dosyasında H2 dependency'sinin olduğundan emin olun.

---

## 📝 Notlar

- İlk çalıştırmada Maven bağımlılıkları indirilecek (1-2 dakika)
- Uygulama her çalıştırmada H2 veritabanını sıfırdan oluşturur
- Örnek veriler otomatik yüklenir
- Uygulamayı durdurmak için IDE'deki kırmızı ⏹️ butonuna tıklayın

