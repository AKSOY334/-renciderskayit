# Uygulamayı Çalıştırma Talimatları

## Hızlı Başlangıç (Veritabanı Kurulumu Gerektirmez)

Uygulama artık H2 in-memory veritabanı kullanıyor. Hiçbir veritabanı kurulumu gerekmez!

## Yöntem 1: IDE'den Çalıştırma (Önerilen)

### IntelliJ IDEA veya Eclipse kullanıyorsanız:

1. Projeyi IDE'nize açın
2. `CourseRegistrationApplication.java` dosyasını bulun
3. Sağ tıklayıp "Run" veya "Run CourseRegistrationApplication" seçin
4. Uygulama başladıktan sonra tarayıcıda `http://localhost:8080` adresine gidin

## Yöntem 2: Maven ile Çalıştırma

Eğer Maven yüklüyse:

```bash
mvn spring-boot:run
```

## Yöntem 3: Maven Wrapper ile (Maven yüklü olmasa bile)

```bash
# Windows
mvnw.cmd spring-boot:run

# Linux/Mac
./mvnw spring-boot:run
```

## Test Kullanıcıları

Uygulama başladıktan sonra şu kullanıcılarla giriş yapabilirsiniz:

- **Kullanıcı Adı:** `student1`
- **Şifre:** `password123`

veya

- **Kullanıcı Adı:** `admin`
- **Şifre:** `password123`

## Özellikler

✅ Veritabanı kurulumu gerektirmez (H2 in-memory kullanıyor)
✅ Otomatik örnek veriler yüklenir
✅ Web arayüzü hazır
✅ REST API çalışıyor

## H2 Veritabanı Konsolu (Opsiyonel)

Uygulama çalışırken veritabanını görmek isterseniz:
- Tarayıcıda `http://localhost:8080/h2-console` adresine gidin
- JDBC URL: `jdbc:h2:mem:university_db`
- Kullanıcı Adı: `sa`
- Şifre: (boş bırakın)

## Sorun Giderme

### Port 8080 kullanımda hatası
`application.properties` dosyasında `server.port=8080` satırını değiştirin (örn: `server.port=8081`)

### Java sürümü hatası
Java 17 veya üzeri gerekli. Kontrol edin: `java -version`

