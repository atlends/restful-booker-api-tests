package com.atlends.booker.tests;

import com.atlends.booker.base.BaseTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

@Tag("regression")
@DisplayName("Health Check")
class HealthCheckTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("GET /ping -> servis ayakta olmalı (201) ve hızlı cevap vermeli")
    void pingReturnsCreated() {
        given()
                .spec(REQUEST_SPEC)
            .when()
                .get("/ping")
            .then()
                .spec(FAST_RESPONSE_SPEC)
                // Not: API "ayaktayım" cevabını standart dışı olarak 201 ile veriyor.
                .statusCode(201);
    }
}
