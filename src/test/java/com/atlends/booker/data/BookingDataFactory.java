package com.atlends.booker.data;

import com.atlends.booker.model.Booking;
import com.atlends.booker.model.BookingDates;

import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Test verisi üreten sınıf.
 * Her çağrıda benzersiz bir rezervasyon üretir; böylece testler birbirinin verisine
 * ya da API'deki hazır kayıtlara bağımlı kalmaz.
 */
public final class BookingDataFactory {

    private BookingDataFactory() {
    }

    public static Booking newBooking() {
        LocalDate checkin = LocalDate.now().plusDays(30);
        return new Booking(
                "Sena",
                "Test-" + UUID.randomUUID().toString().substring(0, 8),
                ThreadLocalRandom.current().nextInt(100, 1000),
                true,
                new BookingDates(checkin.toString(), checkin.plusDays(5).toString()),
                "Breakfast"
        );
    }

    /** Var olan bir rezervasyonun tüm alanları değiştirilmiş hali (PUT testi için). */
    public static Booking updatedVersionOf(Booking original) {
        LocalDate checkin = LocalDate.parse(original.bookingdates().checkin()).plusDays(10);
        return new Booking(
                original.firstname(),
                original.lastname(),
                original.totalprice() + 50,
                !original.depositpaid(),
                new BookingDates(checkin.toString(), checkin.plusDays(3).toString()),
                "Late checkout"
        );
    }
}
