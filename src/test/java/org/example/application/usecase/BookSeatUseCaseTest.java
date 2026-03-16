package org.example.application.usecase;

import org.example.application.dto.BookingRequest;
import org.example.application.dto.BookingResponse;
import org.example.domain.model.Movie;
import org.example.domain.model.Seat;
import org.example.domain.model.Session;
import org.example.domain.repository.BookingRepository;
import org.example.domain.repository.SessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BookSeatUseCaseTest {
    private SessionRepository sessionRepository;
    private BookingRepository bookingRepository;
    private BookSeatUseCase bookSeatUseCase;

    @BeforeEach
    void setUp() {
        sessionRepository = Mockito.mock(SessionRepository.class);
        bookingRepository = Mockito.mock(BookingRepository.class);
        bookSeatUseCase = new BookSeatUseCase(sessionRepository, bookingRepository);
    }

    @Test
    void execute_SuccessfulBooking() {
        // Arrange
        String sessionId = "session-1";
        Movie movie = new Movie("m1", "Test Movie", 120);
        Session session = new Session(sessionId, movie, LocalDateTime.now().plusDays(1), 10, 10);
        Seat seat = new Seat(1, 1);
        BookingRequest request = new BookingRequest(sessionId, seat);

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));

        // Act
        BookingResponse response = bookSeatUseCase.execute(request);

        // Assert
        assertTrue(response.success());
        assertEquals("Booking confirmed", response.message());
        assertNotNull(response.booking());
        assertEquals(seat, response.booking().seat());
        
        verify(bookingRepository, times(1)).save(any());
        verify(sessionRepository, times(1)).save(session);
    }

    @Test
    void execute_SessionNotFound() {
        // Arrange
        String sessionId = "non-existent";
        BookingRequest request = new BookingRequest(sessionId, new Seat(1, 1));
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.empty());

        // Act
        BookingResponse response = bookSeatUseCase.execute(request);

        // Assert
        assertFalse(response.success());
        assertEquals("Session not found", response.message());
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void execute_SeatAlreadyBooked() {
        // Arrange
        String sessionId = "session-1";
        Movie movie = new Movie("m1", "Test Movie", 120);
        Session session = new Session(sessionId, movie, LocalDateTime.now().plusDays(1), 10, 10);
        Seat seat = new Seat(1, 1);
        session.bookSeat(seat); // Already booked

        BookingRequest request = new BookingRequest(sessionId, seat);
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));

        // Act
        BookingResponse response = bookSeatUseCase.execute(request);

        // Assert
        assertFalse(response.success());
        assertEquals("Seat is not available or invalid", response.message());
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void execute_InvalidSeat() {
        // Arrange
        String sessionId = "session-1";
        Movie movie = new Movie("m1", "Test Movie", 120);
        Session session = new Session(sessionId, movie, LocalDateTime.now().plusDays(1), 10, 10);
        Seat invalidSeat = new Seat(11, 1); // Row 11 is out of 10

        BookingRequest request = new BookingRequest(sessionId, invalidSeat);
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));

        // Act
        BookingResponse response = bookSeatUseCase.execute(request);

        // Assert
        assertFalse(response.success());
        assertEquals("Seat is not available or invalid", response.message());
    }
}
