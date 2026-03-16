package org.example.infrastructure.ui;

import org.example.application.dto.BookingRequest;
import org.example.application.dto.BookingResponse;
import org.example.application.usecase.BookSeatUseCase;
import org.example.domain.model.Seat;
import org.example.domain.model.Session;
import org.example.domain.repository.SessionRepository;

import javax.swing.*;
import java.awt.*;

public class GuiBookingController extends JFrame {
    private final BookSeatUseCase bookSeatUseCase;
    private final SessionRepository sessionRepository;
    private final String sessionId;

    private JTextArea logArea;
    private JTextField rowField;
    private JTextField seatField;

    public GuiBookingController(BookSeatUseCase bookSeatUseCase, SessionRepository sessionRepository, String sessionId) {
        this.bookSeatUseCase = bookSeatUseCase;
        this.sessionRepository = sessionRepository;
        this.sessionId = sessionId;

        setTitle("Cinema Booking System - GUI");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        refreshInfo();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new GridLayout(2, 1));
        headerPanel.add(new JLabel("Session ID: " + sessionId, SwingConstants.CENTER));
        add(headerPanel, BorderLayout.NORTH);

        // Center Log
        logArea = new JTextArea();
        logArea.setEditable(false);
        add(new JScrollPane(logArea), BorderLayout.CENTER);

        // Input Panel
        JPanel inputPanel = new JPanel(new FlowLayout());
        inputPanel.add(new JLabel("Row:"));
        rowField = new JTextField(3);
        inputPanel.add(rowField);
        inputPanel.add(new JLabel("Seat:"));
        seatField = new JTextField(3);
        inputPanel.add(seatField);

        JButton bookButton = new JButton("Book Seat");
        bookButton.addActionListener(e -> handleBooking());
        inputPanel.add(bookButton);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshInfo());
        inputPanel.add(refreshButton);

        JButton demoButton = new JButton("Demo Mode");
        demoButton.setBackground(Color.LIGHT_GRAY);
        demoButton.addActionListener(e -> runDemo());
        inputPanel.add(demoButton);

        add(inputPanel, BorderLayout.SOUTH);
    }

    private void runDemo() {
        logArea.append("\n--- Running Demo Mode ---\n");
        int[][] demoSeats = {{1, 1}, {1, 2}, {2, 5}, {5, 5}};
        for (int[] seat : demoSeats) {
            try {
                BookingRequest request = new BookingRequest(sessionId, new Seat(seat[0], seat[1]));
                BookingResponse response = bookSeatUseCase.execute(request);
                if (response.success()) {
                    logArea.append("DEMO SUCCESS: Booked Row " + seat[0] + " Seat " + seat[1] + "\n");
                } else {
                    logArea.append("DEMO INFO: Row " + seat[0] + " Seat " + seat[1] + " - " + response.message() + "\n");
                }
            } catch (Exception ex) {
                logArea.append("DEMO ERROR: " + ex.getMessage() + "\n");
            }
        }
        logArea.append("--- Demo Mode Finished ---\n\n");
        refreshInfo();
    }

    private void handleBooking() {
        try {
            int row = Integer.parseInt(rowField.getText());
            int seatNum = Integer.parseInt(seatField.getText());

            BookingRequest request = new BookingRequest(sessionId, new Seat(row, seatNum));
            BookingResponse response = bookSeatUseCase.execute(request);

            if (response.success()) {
                logArea.append("SUCCESS: " + response.message() + "\n");
                logArea.append("Booking ID: " + response.booking().id() + "\n");
            } else {
                logArea.append("ERROR: " + response.message() + "\n");
            }
            refreshInfo();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid row and seat numbers.");
        }
    }

    private void refreshInfo() {
        sessionRepository.findById(sessionId).ifPresentOrElse(session -> {
            StringBuilder sb = new StringBuilder();
            sb.append("Movie: ").append(session.getMovie().title()).append("\n");
            sb.append("Time: ").append(session.getStartTime()).append("\n");
            sb.append("Capacity: ").append(session.getTotalRows()).append("x").append(session.getSeatsPerRow()).append("\n");
            sb.append("Booked Seats: ").append(session.getBookedSeats().size()).append("\n");
            sb.append("List of booked seats:\n");
            for (Seat s : session.getBookedSeats()) {
                sb.append("  R").append(s.row()).append(" S").append(s.number()).append("\n");
            }
            logArea.setText(sb.toString());
        }, () -> logArea.setText("Session not found!"));
    }

    public void start() {
        SwingUtilities.invokeLater(() -> setVisible(true));
    }
}
