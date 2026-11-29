package com.studytracker.service;

import java.time.LocalDate;
import java.util.Map;

/**
 * Totals for one week, all in minutes.
 *
 * @param minutesByCourse courses studied this week, most minutes first
 * @param minutesByDay    all seven days Monday to Sunday, with 0 for days off
 */
public record WeekStats(
        Week week,
        int totalMinutes,
        int sessionCount,
        Map<String, Integer> minutesByCourse,
        Map<LocalDate, Integer> minutesByDay) {}
