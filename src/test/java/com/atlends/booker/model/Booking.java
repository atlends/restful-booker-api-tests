package com.atlends.booker.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Bir rezervasyonun JSON karşılığı.
 * Record kullandığımız için equals() otomatik gelir: iki rezervasyonu tek satırda karşılaştırabiliriz.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Booking(
        String firstname,
        String lastname,
        int totalprice,
        boolean depositpaid,
        BookingDates bookingdates,
        String additionalneeds
) {
}
