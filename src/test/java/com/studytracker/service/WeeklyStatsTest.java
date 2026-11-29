package com.studytracker.service;

import static org.junit.jupiter.api.Assertions.*;

import com.studytracker.repository.SessionRepository;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class WeeklyStatsTest {

    // A Sunday. Its week runs Mon 2026-11-23 through Sun 2026-11-29.
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 29);
    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 23);

    @TempDir
    Path tempDir;

    private StudyService service;

    @BeforeEach
    void setUp() {
        service = new StudyService(new SessionRepository(tempDir.resolve("sessions.json")));
    }

    @Test
    void emptyWeekHasZeroTotalsButAllSevenDays() {
        var stats = service.weeklyStats(TODAY);

        assertEquals(0, stats.totalMinutes());
        assertEquals(0, stats.sessionCount());
        assertTrue(stats.minutesByCourse().isEmpty());
        assertEquals(7, stats.minutesByDay().size());
        assertTrue(stats.minutesByDay().values().stream().allMatch(m -> m == 0));
    }

    @Test
    void totalsAddUpAcrossCoursesAndDays() {
        service.log("Calc 2", 90, MONDAY, "");
        service.log("Calc 2", 30, MONDAY, "");
        service.log("Physics", 45, TODAY, "");

        var stats = service.weeklyStats(TODAY);

        assertEquals(165, stats.totalMinutes());
        assertEquals(3, stats.sessionCount());
        assertEquals(120, stats.minutesByCourse().get("Calc 2"));
        assertEquals(45, stats.minutesByCourse().get("Physics"));
        assertEquals(120, stats.minutesByDay().get(MONDAY));
        assertEquals(45, stats.minutesByDay().get(TODAY));
        assertEquals(0, stats.minutesByDay().get(MONDAY.plusDays(2)));
    }

    @Test
    void coursesAreSortedMostStudiedFirst() {
        service.log("Art", 20, MONDAY, "");
        service.log("Calc 2", 90, MONDAY, "");
        service.log("Physics", 45, MONDAY, "");

        var courses = List.copyOf(service.weeklyStats(TODAY).minutesByCourse().keySet());

        assertEquals(List.of("Calc 2", "Physics", "Art"), courses);
    }

    @Test
    void daysRunMondayToSundayInOrder() {
        var days = List.copyOf(service.weeklyStats(TODAY).minutesByDay().keySet());

        assertEquals(MONDAY, days.get(0));
        assertEquals(TODAY, days.get(6));
    }

    @Test
    void sessionsOutsideTheWeekAreIgnoredAtTheBoundaries() {
        service.log("Last Sunday", 100, MONDAY.minusDays(1), "");
        service.log("Next Monday", 100, TODAY.plusDays(1), "");
        service.log("Inside", 30, MONDAY, "");

        var stats = service.weeklyStats(TODAY);

        assertEquals(30, stats.totalMinutes());
        assertEquals(1, stats.sessionCount());
    }

    @Test
    void sundayLogCountsInTheWeekThatEndsOnIt() {
        service.log("Late night", 60, TODAY, "");

        assertEquals(60, service.weeklyStats(MONDAY).totalMinutes());
    }
}
