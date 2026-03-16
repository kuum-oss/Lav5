package org.example.infrastructure.ui;

import org.example.application.dto.BookingRequest;
import org.example.application.dto.BookingResponse;
import org.example.application.usecase.BookSeatUseCase;
import org.example.domain.model.Seat;

public class ConsoleBookingController {
    private final BookSeatUseCase bookSeatUseCase;

    public ConsoleBookingController(BookSeatUseCase bookSeatUseCase) {
        this.bookSeatUseCase = bookSeatUseCase;
    }

    public void bookSeat(String sessionId, int row, int number) {
        BookingRequest request = new BookingRequest(sessionId, new Seat(row, number));
        BookingResponse response = bookSeatUseCase.execute(request);

        if (response.success()) {
            System.out.println("SUCCESS: " + response.message());
            System.out.println("Booking Details: " + response.booking());
        } else {
            System.out.println("ERROR: " + response.message());
        }
    }
}
