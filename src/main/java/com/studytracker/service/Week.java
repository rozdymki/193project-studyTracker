package com.studytracker.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

/**
 * A calendar week, Monday through Sunday (both days included).
 *
 * Weeks start on Monday for the whole app. Both `list --week` and
 * `stats --week` use this class, so they always agree on week boundaries.
 */
public record Week(LocalDate start, LocalDate end) {

    /** The week that contains the given date. */
    public static Week containing(LocalDate date) {
        var monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return new Week(monday, monday.plusDays(6));
    }

    /** True if the date falls on or between this week's Monday and Sunday. */
    public boolean contains(LocalDate date) {
        return !date.isBefore(start) && !date.isAfter(end);
    }
}
