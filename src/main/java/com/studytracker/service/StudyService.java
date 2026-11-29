package com.studytracker.service;

import com.studytracker.model.StudySession;
import com.studytracker.repository.SessionRepository;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * The app's business logic. The CLI calls this layer, and this layer calls
 * the repository, so commands never touch the JSON file directly.
 */
public class StudyService {

    private static final Comparator<StudySession> OLDEST_FIRST =
            Comparator.comparing(StudySession::date).thenComparingInt(StudySession::id);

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

    /** Every saved session, oldest first. */
    public List<StudySession> listAll() {
        return repository.loadAll().stream().sorted(OLDEST_FIRST).toList();
    }

    /** Sessions in the Monday-to-Sunday week containing {@code today}, oldest first. */
    public List<StudySession> listWeek(LocalDate today) {
        var week = Week.containing(today);
        return listAll().stream().filter(s -> week.contains(s.date())).toList();
    }
}
