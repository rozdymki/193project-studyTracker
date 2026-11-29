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

class StatsCommandTest {

    @TempDir
    Path tempDir;

    private StudyService service;
    private CommandLine cmd;
    private StringWriter out;
    private StringWriter err;

    @BeforeEach
    void setUp() {
        service = new StudyService(new SessionRepository(tempDir.resolve("sessions.json")));
        cmd = StudyTracker.commandLine(service);
        out = new StringWriter();
        err = new StringWriter();
        cmd.setOut(new PrintWriter(out));
        cmd.setErr(new PrintWriter(err));
    }

    @Test
    void emptyWeekShowsFriendlyMessage() {
        int code = cmd.execute("stats", "--week");

        assertEquals(0, code);
        assertTrue(out.toString().contains("No sessions logged this week."));
    }

    @Test
    void showsTotalPerCourseAndPerDay() {
        var today = LocalDate.now();
        service.log("Calc 2", 90, today, "");
        service.log("Physics", 45, today, "");

        int code = cmd.execute("stats", "--week");
        var text = out.toString();

        assertEquals(0, code);
        assertTrue(text.contains("Total: 2h 15m across 2 sessions"));
        assertTrue(text.contains("By course"));
        assertTrue(text.contains("Calc 2"));
        assertTrue(text.contains("1h 30m"));
        assertTrue(text.contains("By day"));
        assertTrue(text.contains(today.toString()));
    }

    @Test
    void weekFlagIsOptional() {
        service.log("Calc 2", 30, LocalDate.now(), "");

        assertEquals(0, cmd.execute("stats"));
        assertTrue(out.toString().contains("Total: 30m across 1 session"));
    }

    @Test
    void oldSessionsAreNotCounted() {
        service.log("Art History", 60, LocalDate.now().minusDays(14), "");

        cmd.execute("stats", "--week");

        assertFalse(out.toString().contains("Art History"));
    }
}
