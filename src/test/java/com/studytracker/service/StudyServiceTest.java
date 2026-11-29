package com.studytracker.service;

import static org.junit.jupiter.api.Assertions.*;

import com.studytracker.repository.SessionRepository;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StudyServiceTest {

    private static final LocalDate DAY = LocalDate.of(2026, 11, 28);

    @TempDir
    Path tempDir;

    private SessionRepository repo;
    private StudyService service;

    @BeforeEach
    void setUp() {
        repo = new SessionRepository(tempDir.resolve("sessions.json"));
        service = new StudyService(repo);
    }

    @Test
    void logSavesTheSession() {
        var session = service.log("Calc 2", 90, DAY, "series review");

        assertEquals(1, session.id());
        assertEquals(1, repo.loadAll().size());
        assertEquals(session, repo.loadAll().get(0));
    }

    @Test
    void idsIncreaseWithEachSession() {
        service.log("Calc 2", 30, DAY, "");
        var second = service.log("Physics", 45, DAY, "");

        assertEquals(2, second.id());
    }

    @Test
    void invalidSessionIsRejectedAndNotSaved() {
        assertThrows(IllegalArgumentException.class, () -> service.log("Calc 2", 0, DAY, ""));
        assertThrows(IllegalArgumentException.class, () -> service.log("   ", 30, DAY, ""));

        assertTrue(repo.loadAll().isEmpty());
    }
}
