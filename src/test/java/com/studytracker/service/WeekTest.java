package com.studytracker.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class WeekTest {

    // 2026-11-23 is a Monday and 2026-11-29 is the Sunday that ends that week.
    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 23);
    private static final LocalDate SUNDAY = LocalDate.of(2026, 11, 29);

    @Test
    void midweekDateGivesMondayToSunday() {
        var week = Week.containing(LocalDate.of(2026, 11, 26));

        assertEquals(MONDAY, week.start());
        assertEquals(SUNDAY, week.end());
    }

    @Test
    void mondayStartsItsOwnWeek() {
        assertEquals(MONDAY, Week.containing(MONDAY).start());
    }

    @Test
    void sundayBelongsToTheWeekThatEndsOnIt() {
        var week = Week.containing(SUNDAY);

        assertEquals(MONDAY, week.start());
        assertEquals(SUNDAY, week.end());
    }

    @Test
    void nextMondayStartsANewWeek() {
        assertEquals(SUNDAY.plusDays(1), Week.containing(SUNDAY.plusDays(1)).start());
    }

    @Test
    void containsIncludesBothEndsButNothingOutside() {
        var week = Week.containing(MONDAY);

        assertTrue(week.contains(MONDAY));
        assertTrue(week.contains(SUNDAY));
        assertFalse(week.contains(MONDAY.minusDays(1)));
        assertFalse(week.contains(SUNDAY.plusDays(1)));
    }

    @Test
    void weekCanCrossAMonthAndYearBoundary() {
        var week = Week.containing(LocalDate.of(2027, 1, 1)); // a Friday

        assertEquals(LocalDate.of(2026, 12, 28), week.start());
        assertEquals(LocalDate.of(2027, 1, 3), week.end());
    }
}
