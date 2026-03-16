package org.example.infrastructure.repository;

import org.example.domain.model.Booking;
import org.example.domain.model.Seat;
import org.example.domain.repository.BookingRepository;

import java.sql.*;

public class MySqlBookingRepository implements BookingRepository {
    private final String url;
    private final String user;
    private final String password;

    public MySqlBookingRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
        initDatabase();
    }

    private void initDatabase() {
        String createBookings = "CREATE TABLE IF NOT EXISTS bookings (" +
                "id VARCHAR(255) PRIMARY KEY, " +
                "session_id VARCHAR(255), " +
                "row_num INT, " +
                "seat_num INT, " +
                "booked_at DATETIME, " +
                "FOREIGN KEY (session_id) REFERENCES sessions(id))";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {
            stmt.execute(createBookings);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void save(Booking booking) {
        String sql = "INSERT INTO bookings (id, session_id, row_num, seat_num, booked_at) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, booking.id());
            pstmt.setString(2, booking.sessionId());
            pstmt.setInt(3, booking.seat().row());
            pstmt.setInt(4, booking.seat().number());
            pstmt.setTimestamp(5, Timestamp.valueOf(booking.bookedAt()));
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
