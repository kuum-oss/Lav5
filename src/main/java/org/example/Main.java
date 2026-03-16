package org.example;

import org.example.application.usecase.BookSeatUseCase;
import org.example.domain.model.Movie;
import org.example.domain.model.Session;
import org.example.domain.repository.BookingRepository;
import org.example.domain.repository.SessionRepository;
import org.example.infrastructure.repository.MySqlBookingRepository;
import org.example.infrastructure.repository.MySqlSessionRepository;
import org.example.infrastructure.ui.ConsoleBookingController;
import org.example.infrastructure.ui.GuiBookingController;

import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) {
        boolean useMySql = args.length > 0 && args[0].equalsIgnoreCase("mysql");
        
        SessionRepository sessionRepository;
        BookingRepository bookingRepository;

        if (useMySql) {
            String url = "jdbc:mysql://localhost:3306/admission_system?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC&createDatabaseIfNotExist=true";
            String user = "root";
            String password = "74542474";
            sessionRepository = new MySqlSessionRepository(url, user, password);
            bookingRepository = new MySqlBookingRepository(url, user, password);
            System.out.println("Using MySql Persistence (Real)");
        } else {
            // InMemo setup
            sessionRepository = new org.example.infrastructure.repository.InMemorySessionRepository();
            bookingRepository = new org.example.infrastructure.repository.InMemoryBookingRepository();
            System.out.println("Using InMemory Persistence (Mock)");
        }

        // Application setup
        BookSeatUseCase bookSeatUseCase = new BookSeatUseCase(sessionRepository, bookingRepository);

        // Seed data
        String sessionId = "session-123";
        if (sessionRepository.findById(sessionId).isEmpty()) {
            org.example.domain.model.Movie movie = new org.example.domain.model.Movie("1", "Inception", 148);
            org.example.domain.model.Session session = new org.example.domain.model.Session(sessionId, movie, LocalDateTime.now().plusDays(1), 10, 10);
            sessionRepository.save(session);
            System.out.println("Seed data added.");
        }

        // GUI setup
        GuiBookingController guiController = new GuiBookingController(bookSeatUseCase, sessionRepository, sessionId);
        guiController.start();

        // Console setup
        ConsoleBookingController consoleController = new ConsoleBookingController(bookSeatUseCase);
        System.out.println("Console API available through code.");

        // Web API setup
        org.example.infrastructure.web.WebBookingController webController = new org.example.infrastructure.web.WebBookingController(bookSeatUseCase, sessionRepository);
        webController.start(4567);

        System.out.println("--- Cinema Booking System ---");
        System.out.println("Mode: " + (useMySql ? "MySQL" : "InMemory"));
        System.out.println("GUI launched.");
        System.out.println("Console API available.");
        System.out.println("Web API available at http://localhost:4567");
    }
}
