package com.atlends.booker.tests;

import com.atlends.booker.base.BaseTest;
import com.atlends.booker.config.ApiConfig;
import com.atlends.booker.model.AuthRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;

@Tag("regression")
@DisplayName("Kimlik Doğrulama (POST /auth)")
class AuthTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("Doğru kullanıcı adı ve şifre -> token dönmeli")
    void validCredentialsReturnToken() {
        given()
                .spec(REQUEST_SPEC)
                .body(new AuthRequest(ApiConfig.USERNAME, ApiConfig.PASSWORD))
            .when()
                .post("/auth")
            .then()
                .spec(FAST_RESPONSE_SPEC)
                .statusCode(200)
                .body("token", not(emptyOrNullString()));
    }

    @Test
    @DisplayName("Yanlış şifre -> token dönmemeli, 'Bad credentials' mesajı gelmeli")
    void invalidCredentialsAreRejected() {
        given()
                .spec(REQUEST_SPEC)
                .body(new AuthRequest(ApiConfig.USERNAME, "yanlis-sifre"))
            .when()
                .post("/auth")
            .then()
                .spec(FAST_RESPONSE_SPEC)
                // Not: API hatalı girişte bile 200 dönüyor; hatayı body'deki mesajdan anlıyoruz.
                .statusCode(200)
                .body("reason", equalTo("Bad credentials"))
                .body("token", nullValue());
    }
}
