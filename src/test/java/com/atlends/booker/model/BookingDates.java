package com.atlends.booker.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Giriş ve çıkış tarihleri, "yyyy-MM-dd" biçiminde. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record BookingDates(String checkin, String checkout) {
}
