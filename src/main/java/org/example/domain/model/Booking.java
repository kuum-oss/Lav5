package org.example.domain.model;

import java.time.LocalDateTime;

public record Booking(String id, String sessionId, Seat seat, LocalDateTime bookedAt) {
}
