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

class ListCommandTest {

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
    void emptyListShowsFriendlyMessage() {
        int code = cmd.execute("list");

        assertEquals(0, code);
        assertTrue(out.toString().contains("No sessions logged yet."));
    }

    @Test
    void listShowsEverySessionOldestFirstWithTotal() {
        var today = LocalDate.now();
        service.log("Physics", 45, today, "lab prep");
        service.log("Calc 2", 90, today.minusDays(20), "");

        int code = cmd.execute("list");
        var text = out.toString();

        assertEquals(0, code);
        assertTrue(text.contains("All sessions"));
        assertTrue(text.contains("lab prep"));
        assertTrue(text.indexOf("Calc 2") < text.indexOf("Physics"), "older session should come first");
        assertTrue(text.contains("Total: 2h 15m across 2 sessions"));
    }

    @Test
    void weekFilterHidesSessionsFromOtherWeeks() {
        var today = LocalDate.now();
        service.log("Physics", 45, today, "");
        service.log("Art History", 60, today.minusDays(14), "");

        int code = cmd.execute("list", "--week");
        var text = out.toString();

        assertEquals(0, code);
        assertTrue(text.contains("Week of "));
        assertTrue(text.contains("Physics"));
        assertFalse(text.contains("Art History"));
        assertTrue(text.contains("Total: 45m across 1 session"));
    }

    @Test
    void weekFilterWithNothingThisWeekShowsFriendlyMessage() {
        service.log("Art History", 60, LocalDate.now().minusDays(14), "");

        int code = cmd.execute("list", "--week");

        assertEquals(0, code);
        assertTrue(out.toString().contains("No sessions logged this week."));
    }

    @Test
    void corruptedFileShowsErrorInsteadOfStackTrace() throws Exception {
        java.nio.file.Files.writeString(tempDir.resolve("sessions.json"), "{ not json");

        int code = cmd.execute("list");

        assertEquals(1, code);
        assertTrue(err.toString().contains("Error:"));
    }
}
