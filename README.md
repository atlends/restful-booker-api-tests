# Restful-Booker API Otomatik Regresyon Testleri

Yazılım Test Mühendisliği dersi final projesi.
[Restful-Booker](https://restful-booker.herokuapp.com) servisinin otomatik regresyon testleri; **Java + Maven + JUnit 5 + Rest Assured** ile yazıldı.

**Hazırlayan:** Senanur Özcan (24111005), Kapadokya Üniversitesi

## Kullanılan teknolojiler

| Araç | Görevi |
|---|---|
| Java 21 | Programlama dili |
| Maven | Bağımlılık yönetimi ve testleri çalıştırma (`mvn test`) |
| JUnit 5 | Test çerçevesi (`@Test`, `@Tag`, `@DisplayName`) |
| Rest Assured 5 | HTTP isteği gönderme ve cevabı doğrulama (given / when / then) |
| Jackson | Java nesnesi ↔ JSON dönüşümü |
| JSON Schema Validator | Cevabın yapısını şemaya göre doğrulama |
| GitHub Actions | Testlerin her push'ta ve her gün otomatik çalışması (CI) |

## Proje yapısı

```
src/test/java/com/atlends/booker/
├── config/ApiConfig.java            Ortam ayarları (adres, süre limiti, kullanıcı)
├── base/BaseTest.java               Ortak request/response spec, yardımcı metotlar
├── model/                           Booking, BookingDates, AuthRequest (Java record)
├── data/BookingDataFactory.java     Her test için benzersiz test verisi üretimi
└── tests/                           Test sınıfları
src/test/resources/schemas/          JSON Schema dosyaları
.github/workflows/api-tests.yml      CI tanımı
docs/                                Sunum dosyası
```

## Test senaryoları

Her istekte üç kontrol yapılır: **status code**, **body içindeki değerler** ve **cevap süresi** (varsayılan < 3000 ms).

| Sınıf | Metot | Senaryo | Beklenen |
|---|---|---|---|
| HealthCheckTest | GET `/ping` | Servis ayakta mı | 201 |
| AuthTest | POST `/auth` | Doğru kullanıcı adı ve şifre | 200, token dolu |
| AuthTest | POST `/auth` | Yanlış şifre (negatif) | `reason = Bad credentials`, token yok |
| CreateBookingTest | POST `/booking` | Body ile rezervasyon oluşturma | 200, `bookingid > 0`, tüm alanlar aynen döner, şemaya uyar |
| GetBookingTest | GET `/booking/{id}` | Oluşturulan kaydı okuma | 200, gönderilen kayıtla birebir aynı |
| GetBookingTest | GET `/booking` | Tüm kayıtları listeleme | 200, liste boş değil |
| GetBookingTest | GET `/booking?firstname&lastname` | İsimle filtreleme | Oluşturulan id listede |
| GetBookingTest | GET `/booking/999999999` | Olmayan kayıt (negatif) | 404 |
| UpdateDeleteBookingTest | PUT `/booking/{id}` | Token ile güncelleme | 200, tüm alanlar güncel |
| UpdateDeleteBookingTest | PUT `/booking/{id}` | Token olmadan (negatif) | 403 |
| UpdateDeleteBookingTest | DELETE `/booking/{id}` | Token ile silme, sonra okuma | 201, ardından 404 |

## Çalıştırma

```bash
# Tüm regresyon testleri
mvn test

# Sadece kritik (smoke) testler
mvn test -Dgroups=smoke

# Süre limitini değiştirerek
mvn test -DmaxResponseTimeMs=2000

# Tek bir test sınıfı
mvn test -Dtest=CreateBookingTest
```

Raporlar `target/surefire-reports/` klasörüne yazılır.

## Uygulanan iyi pratikler

- **Test bağımsızlığı:** API her 10 dakikada sıfırlandığı için hiçbir test hazır veriye güvenmez; her test kendi rezervasyonunu oluşturur.
- **Tekrarsız kod (DRY):** Ortak adres, header'lar ve süre kontrolü `BaseTest` içinde bir kez tanımlanır.
- **Ayarların koddan ayrılması:** Adres, süre limiti ve kullanıcı bilgisi `ApiConfig` içindedir ve komut satırından değiştirilebilir.
- **Tip güvenli veri:** Request ve response için Java record modelleri; tüm alanlar tek `assertEquals` ile karşılaştırılır.
- **Pozitif ve negatif senaryolar:** Sadece "çalışıyor mu" değil, "hatalı girişe doğru tepki veriyor mu" da test edilir.
- **Sözleşme (şema) testi:** Cevabın alan adları ve tipleri JSON Schema ile doğrulanır.
- **Okunabilir raporlar:** `@DisplayName` ile Türkçe senaryo adları, `@Tag` ile smoke/regression gruplaması.
- **Hata ayıklama:** Test kalırsa istek ve cevap otomatik olarak loglanır.
- **Sürekli entegrasyon:** GitHub Actions testleri her push'ta ve her gün otomatik çalıştırır.

## Testlerin yakaladığı API davranışları

Restful-Booker bilerek hatalar içeren bir eğitim API'sidir. Testler bu standart dışı davranışları belgeliyor:

- `GET /ping` sağlık kontrolünde 200 yerine **201** dönüyor.
- `POST /booking` yeni kayıt oluşturduğunda 201 yerine **200** dönüyor.
- `POST /auth` yanlış şifrede 401 yerine **200** dönüyor; hata sadece body'deki mesajdan anlaşılıyor.
- `DELETE` başarılı silmede 200/204 yerine **201** dönüyor.

## Geliştirme sırasında karşılaşılan sorunlar

- **418 I'm a teapot:** Rest Assured'ın `ContentType.JSON` ayarı `Accept` header'ına dört değer yazıyor; Restful-Booker yalnızca `application/json` kabul ettiği için POST istekleri reddedildi. Çözüm: `setAccept("application/json")`.
- **Türkçe sistemde 4xx cevaplarının okunamaması:** Rest Assured 5.5.0, Türkçe dil ayarında "GZIP" ifadesini "gzıp" yapan bir hataya sahipti ve 404/403 cevaplarında çöküyordu. Çözüm: 5.5.5 sürümüne yükseltme ve testlerin İngilizce dil ayarıyla çalıştırılması (`pom.xml` içindeki `argLine`).
