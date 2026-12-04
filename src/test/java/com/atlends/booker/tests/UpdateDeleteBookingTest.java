package com.atlends.booker.tests;

import com.atlends.booker.base.BaseTest;
import com.atlends.booker.data.BookingDataFactory;
import com.atlends.booker.model.Booking;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("regression")
@DisplayName("Rezervasyon Güncelleme ve Silme (PUT / DELETE)")
class UpdateDeleteBookingTest extends BaseTest {

    @Test
    @DisplayName("Token ile PUT -> tüm alanlar güncellenmeli")
    void updateBookingWithToken() {
        Booking original = BookingDataFactory.newBooking();
        int bookingId = createBooking(original);
        Booking updated = BookingDataFactory.updatedVersionOf(original);

        Booking actual = given()
                .spec(REQUEST_SPEC)
                .cookie("token", createToken())       // Yetki: token cookie olarak gönderilir
                .pathParam("id", bookingId)
                .body(updated)
            .when()
                .put("/booking/{id}")
            .then()
                .spec(FAST_RESPONSE_SPEC)
                .statusCode(200)
                .extract().as(Booking.class);

        assertEquals(updated, actual);
    }

    @Test
    @DisplayName("Token olmadan PUT -> 403 Forbidden dönmeli (yetki kontrolü)")
    void updateBookingWithoutTokenIsForbidden() {
        Booking original = BookingDataFactory.newBooking();
        int bookingId = createBooking(original);

        given()
                .spec(REQUEST_SPEC)
                .pathParam("id", bookingId)
                .body(BookingDataFactory.updatedVersionOf(original))
            .when()
                .put("/booking/{id}")
            .then()
                .spec(FAST_RESPONSE_SPEC)
                .statusCode(403);
    }

    @Test
    @DisplayName("Token ile DELETE -> kayıt silinmeli, sonra GET 404 dönmeli")
    void deleteBookingRemovesIt() {
        int bookingId = createBooking(BookingDataFactory.newBooking());

        given()
                .spec(REQUEST_SPEC)
                .cookie("token", createToken())
                .pathParam("id", bookingId)
            .when()
                .delete("/booking/{id}")
            .then()
                .spec(FAST_RESPONSE_SPEC)
                // Not: API başarılı silmede standart 200/204 yerine 201 dönüyor.
                .statusCode(201);

        // Silindiğini doğrula
        given()
                .spec(REQUEST_SPEC)
                .pathParam("id", bookingId)
            .when()
                .get("/booking/{id}")
            .then()
                .statusCode(404);
    }
}
