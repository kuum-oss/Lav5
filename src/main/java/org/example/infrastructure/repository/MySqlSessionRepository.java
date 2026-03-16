package org.example.infrastructure.repository;

import org.example.domain.model.Movie;
import org.example.domain.model.Seat;
import org.example.domain.model.Session;
import org.example.domain.repository.SessionRepository;

import java.sql.*;
import java.util.Optional;

public class MySqlSessionRepository implements SessionRepository {
    private final String url;
    private final String user;
    private final String password;

    public MySqlSessionRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
        initDatabase();
    }

    private void initDatabase() {
        String createMovies = "CREATE TABLE IF NOT EXISTS movies (" +
                "id VARCHAR(255) PRIMARY KEY, " +
                "title VARCHAR(255), " +
                "duration INT)";
        String createSessions = "CREATE TABLE IF NOT EXISTS sessions (" +
                "id VARCHAR(255) PRIMARY KEY, " +
                "movie_id VARCHAR(255), " +
                "start_time DATETIME, " +
                "total_rows INT, " +
                "seats_per_row INT, " +
                "FOREIGN KEY (movie_id) REFERENCES movies(id))";
        String createBookedSeats = "CREATE TABLE IF NOT EXISTS booked_seats (" +
                "session_id VARCHAR(255), " +
                "row_num INT, " +
                "seat_num INT, " +
                "PRIMARY KEY (session_id, row_num, seat_num), " +
                "FOREIGN KEY (session_id) REFERENCES sessions(id))";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {
            stmt.execute(createMovies);
            stmt.execute(createSessions);
            stmt.execute(createBookedSeats);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Optional<Session> findById(String id) {
        String query = "SELECT s.id, s.start_time, s.total_rows, s.seats_per_row, " +
                "m.id as movie_id, m.title, m.duration " +
                "FROM sessions s " +
                "JOIN movies m ON s.movie_id = m.id " +
                "WHERE s.id = ?";
        
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Movie movie = new Movie(rs.getString("movie_id"), rs.getString("title"), rs.getInt("duration"));
                Session session = new Session(
                        rs.getString("id"),
                        movie,
                        rs.getTimestamp("start_time").toLocalDateTime(),
                        rs.getInt("total_rows"),
                        rs.getInt("seats_per_row")
                );
                
                loadBookedSeats(session);
                return Optional.of(session);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    private void loadBookedSeats(Session session) {
        String query = "SELECT row_num, seat_num FROM booked_seats WHERE session_id = ?";
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, session.getId());
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                session.bookSeat(new Seat(rs.getInt("row_num"), rs.getInt("seat_num")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void save(Session session) {
        String upsertMovie = "INSERT INTO movies (id, title, duration) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE title = ?, duration = ?";
        String upsertSession = "INSERT INTO sessions (id, movie_id, start_time, total_rows, seats_per_row) " +
                "VALUES (?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE movie_id = ?, start_time = ?";
        
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement pm = conn.prepareStatement(upsertMovie)) {
                    pm.setString(1, session.getMovie().id());
                    pm.setString(2, session.getMovie().title());
                    pm.setInt(3, session.getMovie().durationInMinutes());
                    pm.setString(4, session.getMovie().title());
                    pm.setInt(5, session.getMovie().durationInMinutes());
                    pm.executeUpdate();
                }
                
                try (PreparedStatement ps = conn.prepareStatement(upsertSession)) {
                    ps.setString(1, session.getId());
                    ps.setString(2, session.getMovie().id());
                    ps.setTimestamp(3, Timestamp.valueOf(session.getStartTime()));
                    ps.setInt(4, session.getTotalRows());
                    ps.setInt(5, session.getSeatsPerRow());
                    ps.setString(6, session.getMovie().id());
                    ps.setTimestamp(7, Timestamp.valueOf(session.getStartTime()));
                    ps.executeUpdate();
                }

                // Upd booked seats
                String insertSeat = "INSERT IGNORE INTO booked_seats (session_id, row_num, seat_num) VALUES (?, ?, ?)";
                try (PreparedStatement pss = conn.prepareStatement(insertSeat)) {
                    for (Seat seat : session.getBookedSeats()) {
                        pss.setString(1, session.getId());
                        pss.setInt(2, seat.row());
                        pss.setInt(3, seat.number());
                        pss.executeUpdate();
                    }
                }
                
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
