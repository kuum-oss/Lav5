package org.example.application.dto;

import org.example.domain.model.Booking;

public record BookingResponse(boolean success, String message, Booking booking) {
    public static BookingResponse success(Booking booking) {
        return new BookingResponse(true, "Booking confirmed", booking);
    }

    public static BookingResponse failure(String message) {
        return new BookingResponse(false, message, null);
    }
}
