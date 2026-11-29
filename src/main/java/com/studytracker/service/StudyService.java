package com.studytracker.service;

import com.studytracker.model.StudySession;
import com.studytracker.repository.SessionRepository;
import java.time.LocalDate;

/**
 * The app's business logic. The CLI calls this layer, and this layer calls
 * the repository, so commands never touch the JSON file directly.
 */
public class StudyService {

    private final SessionRepository repository;

    public StudyService(SessionRepository repository) {
        this.repository = repository;
    }

    /**
     * Creates, validates, and saves a new session.
     *
     * @throws IllegalArgumentException if the course, minutes, or date are invalid
     */
    public StudySession log(String course, int minutes, LocalDate date, String note) {
        var session = new StudySession(repository.nextId(), course, minutes, date, note);
        repository.add(session);
        return session;
    }
}
