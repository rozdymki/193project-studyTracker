package com.studytracker.service;

import com.studytracker.model.StudySession;
import com.studytracker.repository.SessionRepository;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    /** Totals per course and per day for the week containing {@code today}. */
    public WeekStats weeklyStats(LocalDate today) {
        var week = Week.containing(today);
        var sessions = listWeek(today);

        // Every day of the week starts at 0 so days off still show up.
        var byDay = new LinkedHashMap<LocalDate, Integer>();
        for (var day = week.start(); !day.isAfter(week.end()); day = day.plusDays(1)) {
            byDay.put(day, 0);
        }

        var courseTotals = new HashMap<String, Integer>();
        int total = 0;
        for (var s : sessions) {
            byDay.merge(s.date(), s.minutes(), Integer::sum);
            courseTotals.merge(s.course(), s.minutes(), Integer::sum);
            total += s.minutes();
        }

        // Most-studied course first; ties broken alphabetically so output is stable.
        var byCourse = new LinkedHashMap<String, Integer>();
        courseTotals.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .forEach(e -> byCourse.put(e.getKey(), e.getValue()));

        return new WeekStats(week, total, sessions.size(), byCourse, byDay);
    }
}
