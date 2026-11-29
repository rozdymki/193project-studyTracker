package com.studytracker.service;

import static org.junit.jupiter.api.Assertions.*;

import com.studytracker.repository.SessionRepository;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StudyServiceListTest {

    // A Sunday. Its week runs Mon 2026-11-23 through Sun 2026-11-29.
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 29);

    @TempDir
    Path tempDir;

    private StudyService service;

    @BeforeEach
    void setUp() {
        service = new StudyService(new SessionRepository(tempDir.resolve("sessions.json")));
    }

    @Test
    void emptyWhenNothingLogged() {
        assertTrue(service.listAll().isEmpty());
        assertTrue(service.listWeek(TODAY).isEmpty());
    }

    @Test
    void listAllIsSortedOldestFirst() {
        service.log("Physics", 30, TODAY, "");
        service.log("Calc 2", 30, TODAY.minusDays(10), "");
        service.log("Art", 30, TODAY.minusDays(3), "");

        var courses = service.listAll().stream().map(s -> s.course()).toList();

        assertEquals(java.util.List.of("Calc 2", "Art", "Physics"), courses);
    }

    @Test
    void sameDayIsSortedByIdSoLoggingOrderIsKept() {
        service.log("First", 30, TODAY, "");
        service.log("Second", 30, TODAY, "");

        var courses = service.listAll().stream().map(s -> s.course()).toList();

        assertEquals(java.util.List.of("First", "Second"), courses);
    }

    @Test
    void listWeekKeepsOnlyTheCurrentWeek() {
        service.log("Last Sunday", 30, LocalDate.of(2026, 11, 22), "");
        service.log("This Monday", 30, LocalDate.of(2026, 11, 23), "");
        service.log("This Sunday", 30, LocalDate.of(2026, 11, 29), "");
        service.log("Next Monday", 30, LocalDate.of(2026, 11, 30), "");

        var courses = service.listWeek(TODAY).stream().map(s -> s.course()).toList();

        assertEquals(java.util.List.of("This Monday", "This Sunday"), courses);
    }
}
