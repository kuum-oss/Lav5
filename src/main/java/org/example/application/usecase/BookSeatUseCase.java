package org.example.application.usecase;

import org.example.application.dto.BookingRequest;
import org.example.application.dto.BookingResponse;
import org.example.domain.model.Booking;
import org.example.domain.model.Session;
import org.example.domain.repository.BookingRepository;
import org.example.domain.repository.SessionRepository;

import java.time.LocalDateTime;
import java.util.UUID;

public class BookSeatUseCase {
    private final SessionRepository sessionRepository;
    private final BookingRepository bookingRepository;

    public BookSeatUseCase(SessionRepository sessionRepository, BookingRepository bookingRepository) {
        this.sessionRepository = sessionRepository;
        this.bookingRepository = bookingRepository;
    }

    public BookingResponse execute(BookingRequest request) {
        Session session = sessionRepository.findById(request.sessionId())
                .orElse(null);

        if (session == null) {
            return BookingResponse.failure("Session not found");
        }

        if (!session.isSeatAvailable(request.seat())) {
            return BookingResponse.failure("Seat is not available or invalid");
        }

        try {
            session.bookSeat(request.seat());
            Booking booking = new Booking(
                    UUID.randomUUID().toString(),
                    session.getId(),
                    request.seat(),
                    LocalDateTime.now()
            );

            bookingRepository.save(booking);
            sessionRepository.save(session);

            return BookingResponse.success(booking);
        } catch (IllegalArgumentException e) {
            return BookingResponse.failure(e.getMessage());
        }
    }
}
