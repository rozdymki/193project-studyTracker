package com.studytracker.repository;

import static org.junit.jupiter.api.Assertions.*;

import com.studytracker.model.StudySession;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SessionRepositoryTest {

    private static final LocalDate DAY = LocalDate.of(2026, 11, 28);

    @TempDir
    Path tempDir;

    private Path file;
    private SessionRepository repo;

    @BeforeEach
    void setUp() {
        file = tempDir.resolve("sessions.json");
        repo = new SessionRepository(file);
    }

    @Test
    void missingFileGivesEmptyList() {
        assertTrue(repo.loadAll().isEmpty());
    }

    @Test
    void emptyFileGivesEmptyList() throws IOException {
        Files.writeString(file, "");
        assertTrue(repo.loadAll().isEmpty());
    }

    @Test
    void savedSessionsReloadIdentically() {
        var sessions = List.of(
                new StudySession(1, "Calc 2", 90, DAY, "series review"),
                new StudySession(2, "Physics", 45, DAY.minusDays(1), ""));

        repo.saveAll(sessions);

        assertEquals(sessions, repo.loadAll());
    }

    @Test
    void addAppendsToExistingSessions() {
        repo.add(new StudySession(1, "Calc 2", 90, DAY, ""));
        repo.add(new StudySession(2, "Physics", 45, DAY, "lab prep"));

        var loaded = repo.loadAll();
        assertEquals(2, loaded.size());
        assertEquals("Physics", loaded.get(1).course());
    }

    @Test
    void createsMissingParentFolders() {
        var nested = new SessionRepository(tempDir.resolve("a").resolve("b").resolve("sessions.json"));

        nested.add(new StudySession(1, "Calc 2", 30, DAY, ""));

        assertEquals(1, nested.loadAll().size());
    }

    @Test
    void dateIsWrittenAsReadableText() throws IOException {
        repo.add(new StudySession(1, "Calc 2", 30, DAY, ""));

        assertTrue(Files.readString(file).contains("2026-11-28"));
    }

    @Test
    void nextIdStartsAtOneThenIncrements() {
        assertEquals(1, repo.nextId());

        repo.add(new StudySession(1, "Calc 2", 30, DAY, ""));
        repo.add(new StudySession(5, "Physics", 30, DAY, ""));

        assertEquals(6, repo.nextId());
    }

    @Test
    void malformedJsonThrowsClearError() throws IOException {
        Files.writeString(file, "{ this is not valid json");

        var e = assertThrows(RepositoryException.class, () -> repo.loadAll());
        assertTrue(e.getMessage().contains("corrupted"));
    }

    @Test
    void invalidSessionInFileThrowsClearError() throws IOException {
        Files.writeString(file, """
                [{"id": 1, "course": "", "minutes": 30, "date": "2026-11-28", "note": ""}]
                """);

        assertThrows(RepositoryException.class, () -> repo.loadAll());
    }

    @Test
    void noTempFileLeftBehind() throws IOException {
        repo.add(new StudySession(1, "Calc 2", 30, DAY, ""));

        try (var files = Files.list(tempDir)) {
            assertEquals(1, files.count());
        }
    }
}
