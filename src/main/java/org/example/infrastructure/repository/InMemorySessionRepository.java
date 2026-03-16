package org.example.infrastructure.repository;

import org.example.domain.model.Session;
import org.example.domain.repository.SessionRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemorySessionRepository implements SessionRepository {
    private final Map<String, Session> sessions = new HashMap<>();

    @Override
    public Optional<Session> findById(String id) {
        return Optional.ofNullable(sessions.get(id));
    }

    @Override
    public void save(Session session) {
        sessions.put(session.getId(), session);
    }
}
