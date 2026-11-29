package com.studytracker.cli;

import static org.junit.jupiter.api.Assertions.*;

import com.studytracker.repository.SessionRepository;
import com.studytracker.service.StudyService;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class LogCommandTest {

    @TempDir
    Path tempDir;

    private SessionRepository repo;
    private CommandLine cmd;
    private StringWriter out;
    private StringWriter err;

    @BeforeEach
    void setUp() {
        repo = new SessionRepository(tempDir.resolve("sessions.json"));
        cmd = StudyTracker.commandLine(new StudyService(repo));
        out = new StringWriter();
        err = new StringWriter();
        cmd.setOut(new PrintWriter(out));
        cmd.setErr(new PrintWriter(err));
    }

    @Test
    void logsASessionWithAllOptions() {
        int code = cmd.execute("log", "Calc 2", "90", "--note", "series review", "--date", "2026-11-28");

        assertEquals(0, code);
        assertTrue(out.toString().contains("Logged 90 min of Calc 2 on 2026-11-28"));

        var saved = repo.loadAll();
        assertEquals(1, saved.size());
        assertEquals("series review", saved.get(0).note());
        assertEquals(LocalDate.of(2026, 11, 28), saved.get(0).date());
    }

    @Test
    void dateDefaultsToToday() {
        int code = cmd.execute("log", "Physics", "45");

        assertEquals(0, code);
        assertEquals(LocalDate.now(), repo.loadAll().get(0).date());
    }

    @Test
    void zeroMinutesShowsFriendlyErrorAndSavesNothing() {
        int code = cmd.execute("log", "Calc 2", "0");

        assertEquals(1, code);
        assertTrue(err.toString().contains("Minutes must be greater than zero"));
        assertTrue(repo.loadAll().isEmpty());
    }

    @Test
    void nonNumericMinutesIsAUsageError() {
        int code = cmd.execute("log", "Calc 2", "lots");

        assertEquals(2, code);
        assertTrue(repo.loadAll().isEmpty());
    }

    @Test
    void badDateIsAUsageError() {
        int code = cmd.execute("log", "Calc 2", "30", "--date", "not-a-date");

        assertEquals(2, code);
        assertTrue(repo.loadAll().isEmpty());
    }

    @Test
    void missingArgumentsIsAUsageError() {
        assertEquals(2, cmd.execute("log", "Calc 2"));
    }
}
