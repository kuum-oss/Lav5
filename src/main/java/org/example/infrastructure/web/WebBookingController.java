package org.example.infrastructure.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.application.dto.BookingRequest;
import org.example.application.dto.BookingResponse;
import org.example.application.usecase.BookSeatUseCase;
import org.example.domain.model.Seat;
import org.example.domain.repository.SessionRepository;
import spark.Spark;

import java.util.Map;

public class WebBookingController {
    private final BookSeatUseCase bookSeatUseCase;
    private final SessionRepository sessionRepository;
    private final ObjectMapper objectMapper;

    public WebBookingController(BookSeatUseCase bookSeatUseCase, SessionRepository sessionRepository) {
        this.bookSeatUseCase = bookSeatUseCase;
        this.sessionRepository = sessionRepository;
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public void start(int port) {
        Spark.port(port);

        Spark.get("/sessions/:id", (req, res) -> {
            String id = req.params(":id");
            return sessionRepository.findById(id)
                    .map(session -> {
                        res.type("application/json");
                        try {
                            return objectMapper.writeValueAsString(session);
                        } catch (Exception e) {
                            res.status(500);
                            return "{\"error\":\"Internal Server Error\"}";
                        }
                    })
                    .orElseGet(() -> {
                        res.status(404);
                        return "{\"error\":\"Session not found\"}";
                    });
        });

        Spark.post("/book", (req, res) -> {
            try {
                Map<String, Object> body = objectMapper.readValue(req.body(), Map.class);
                String sessionId = (String) body.get("sessionId");
                Map<String, Integer> seatMap = (Map<String, Integer>) body.get("seat");
                Seat seat = new Seat(seatMap.get("row"), seatMap.get("number"));

                BookingRequest request = new BookingRequest(sessionId, seat);
                BookingResponse response = bookSeatUseCase.execute(request);

                res.type("application/json");
                if (!response.success()) {
                    res.status(400);
                }
                return objectMapper.writeValueAsString(response);
            } catch (Exception e) {
                res.status(400);
                return "{\"error\":\"Invalid request format: " + e.getMessage() + "\"}";
            }
        });

        System.out.println("Web API started on port " + port);
    }
}
