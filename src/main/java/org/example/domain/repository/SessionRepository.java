package org.example.domain.repository;

import org.example.domain.model.Session;
import java.util.Optional;

public interface SessionRepository {
    Optional<Session> findById(String id);
    void save(Session session);
}
