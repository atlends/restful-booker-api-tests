package com.atlends.booker.tests;

import com.atlends.booker.base.BaseTest;
import com.atlends.booker.data.BookingDataFactory;
import com.atlends.booker.model.Booking;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("regression")
@DisplayName("Rezervasyon Okuma (GET /booking)")
class GetBookingTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("Oluşturulan rezervasyon id ile okunduğunda birebir aynı dönmeli")
    void getBookingByIdReturnsCreatedBooking() {
        // GIVEN: Önce kendi test verimizi oluşturuyoruz (test bağımsızlığı)
        Booking expected = BookingDataFactory.newBooking();
        int bookingId = createBooking(expected);

        // WHEN + THEN
        Booking actual = given()
                .spec(REQUEST_SPEC)
                .pathParam("id", bookingId)
            .when()
                .get("/booking/{id}")
            .then()
                .spec(FAST_RESPONSE_SPEC)
                .statusCode(200)
                .body("firstname", equalTo(expected.firstname()))
                .body(matchesJsonSchemaInClasspath("schemas/booking-schema.json"))
                .extract().as(Booking.class);       // JSON -> Java nesnesi

        // Tüm alanları tek satırda karşılaştırma (record'un equals() metodu sayesinde)
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Tüm rezervasyonlar listelenmeli ve her kaydın geçerli bir id'si olmalı")
    void getAllBookingsReturnsList() {
        given()
                .spec(REQUEST_SPEC)
            .when()
                .get("/booking")
            .then()
                .spec(FAST_RESPONSE_SPEC)
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("bookingid", everyItem(greaterThan(0)));
    }

    @Test
    @DisplayName("İsimle filtreleme oluşturulan rezervasyonu bulmalı")
    void filterByNameFindsCreatedBooking() {
        Booking booking = BookingDataFactory.newBooking();
        int bookingId = createBooking(booking);

        given()
                .spec(REQUEST_SPEC)
                .queryParam("firstname", booking.firstname())
                .queryParam("lastname", booking.lastname())
            .when()
                .get("/booking")
            .then()
                .spec(FAST_RESPONSE_SPEC)
                .statusCode(200)
                .body("bookingid", hasItem(bookingId));
    }

    @Test
    @DisplayName("Olmayan bir id istendiğinde 404 Not Found dönmeli (negatif test)")
    void nonExistingBookingReturns404() {
        given()
                .spec(REQUEST_SPEC)
                .pathParam("id", 999_999_999)
            .when()
                .get("/booking/{id}")
            .then()
                .spec(FAST_RESPONSE_SPEC)
                .statusCode(404);
    }
}
