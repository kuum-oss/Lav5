package org.example.infrastructure.repository;

import org.example.domain.model.Booking;
import org.example.domain.repository.BookingRepository;

import java.util.ArrayList;
import java.util.List;

public class InMemoryBookingRepository implements BookingRepository {
    private final List<Booking> bookings = new ArrayList<>();

    @Override
    public void save(Booking booking) {
        bookings.add(booking);
    }

    public List<Booking> findAll() {
        return new ArrayList<>(bookings);
    }
}
