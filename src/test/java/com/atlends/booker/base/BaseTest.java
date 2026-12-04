package com.atlends.booker.base;

import com.atlends.booker.config.ApiConfig;
import com.atlends.booker.model.AuthRequest;
import com.atlends.booker.model.Booking;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.lessThan;

/**
 * Tüm test sınıflarının ortak atası.
 * Her testte tekrar edecek ayarları (adres, header'lar, süre limiti) burada bir kez tanımlıyoruz.
 */
public abstract class BaseTest {

    /** Her isteğin ortak kısmı: adres ve JSON header'ları. */
    protected static final RequestSpecification REQUEST_SPEC;

    /** Her cevaptan beklenen ortak kural: belirlenen sürenin altında gelmeli. */
    protected static final ResponseSpecification FAST_RESPONSE_SPEC;

    static {
        // Test kalırsa istek ve cevabın tamamı konsola yazılır; geçerse ekran temiz kalır.
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

        REQUEST_SPEC = new RequestSpecBuilder()
                .setBaseUri(ApiConfig.BASE_URI)
                .setContentType(ContentType.JSON)
                // ContentType.JSON, Accept header'ına dört değer birden yazar.
                // Restful-Booker tek değer bekliyor, yoksa 418 dönüyor.
                .setAccept("application/json")
                .build();

        FAST_RESPONSE_SPEC = new ResponseSpecBuilder()
                .expectResponseTime(lessThan(ApiConfig.MAX_RESPONSE_TIME_MS))
                .build();

        warmUpService();
    }

    /**
     * Servis ücretsiz bir sunucuda çalışıyor ve bir süre istek gelmezse uykuya geçiyor.
     * Testlerden önce bir kez "uyandırıyoruz" ki ilk testin süre kontrolü haksız yere kalmasın.
     */
    private static void warmUpService() {
        try {
            given().baseUri(ApiConfig.BASE_URI).get("/ping");
        } catch (Exception ignored) {
            // Servis cevap vermezse asıl testler zaten anlamlı bir hatayla kalacak.
        }
    }

    /** POST /booking ile yeni rezervasyon oluşturur ve id'sini döndürür. */
    protected static int createBooking(Booking booking) {
        return given()
                .spec(REQUEST_SPEC)
                .body(booking)
            .when()
                .post("/booking")
            .then()
                .statusCode(200)
                .extract().path("bookingid");
    }

    /** POST /auth ile güncelleme/silme işlemleri için gereken token'ı alır. */
    protected static String createToken() {
        return given()
                .spec(REQUEST_SPEC)
                .body(new AuthRequest(ApiConfig.USERNAME, ApiConfig.PASSWORD))
            .when()
                .post("/auth")
            .then()
                .statusCode(200)
                .extract().path("token");
    }
}
