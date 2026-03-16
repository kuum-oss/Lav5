package org.example.application.dto;

import org.example.domain.model.Seat;

public record BookingRequest(String sessionId, Seat seat) {
}
