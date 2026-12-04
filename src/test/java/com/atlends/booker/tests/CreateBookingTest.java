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
import static org.hamcrest.Matchers.greaterThan;

@Tag("regression")
@DisplayName("Rezervasyon Oluşturma (POST /booking)")
class CreateBookingTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("Geçerli body ile POST -> 200, bookingid ve gönderilen veriler aynen dönmeli")
    void createBookingReturnsIdAndEchoesData() {
        // GIVEN: Gönderilecek rezervasyon (request body)
        Booking booking = BookingDataFactory.newBooking();

        given()
                .spec(REQUEST_SPEC)
                .body(booking)                       // Java nesnesi otomatik JSON'a çevrilir
            .when()
                .post("/booking")
            .then()
                // 1) Süre kontrolü
                .spec(FAST_RESPONSE_SPEC)
                // 2) Status code kontrolü (Not: API yeni kayıt için 201 yerine 200 dönüyor)
                .statusCode(200)
                // 3) Body içinde beklenen değerler
                .body("bookingid", greaterThan(0))
                .body("booking.firstname", equalTo(booking.firstname()))
                .body("booking.lastname", equalTo(booking.lastname()))
                .body("booking.totalprice", equalTo(booking.totalprice()))
                .body("booking.depositpaid", equalTo(booking.depositpaid()))
                .body("booking.bookingdates.checkin", equalTo(booking.bookingdates().checkin()))
                .body("booking.bookingdates.checkout", equalTo(booking.bookingdates().checkout()))
                .body("booking.additionalneeds", equalTo(booking.additionalneeds()))
                // 4) Cevabın genel yapısı (alan adları ve tipleri) şemaya uymalı
                .body(matchesJsonSchemaInClasspath("schemas/create-booking-response-schema.json"));
    }
}
