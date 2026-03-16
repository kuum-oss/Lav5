package org.example.domain.model;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class Session {
    private final String id;
    private final Movie movie;
    private final LocalDateTime startTime;
    private final Set<Seat> bookedSeats;
    private final int totalRows;
    private final int seatsPerRow;

    public Session(String id, Movie movie, LocalDateTime startTime, int totalRows, int seatsPerRow) {
        this.id = id;
        this.movie = movie;
        this.startTime = startTime;
        this.totalRows = totalRows;
        this.seatsPerRow = seatsPerRow;
        this.bookedSeats = new HashSet<>();
    }

    public String getId() {
        return id;
    }

    public Movie getMovie() {
        return movie;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public boolean isSeatAvailable(Seat seat) {
        return !bookedSeats.contains(seat) && isValidSeat(seat);
    }

    private boolean isValidSeat(Seat seat) {
        return seat.row() > 0 && seat.row() <= totalRows &&
               seat.number() > 0 && seat.number() <= seatsPerRow;
    }

    public int getTotalRows() {
        return totalRows;
    }

    public int getSeatsPerRow() {
        return seatsPerRow;
    }

    public void bookSeat(Seat seat) {
        if (!isSeatAvailable(seat)) {
            throw new IllegalArgumentException("Seat is already booked or invalid");
        }
        bookedSeats.add(seat);
    }

    public Set<Seat> getBookedSeats() {
        return Collections.unmodifiableSet(bookedSeats);
    }
}
