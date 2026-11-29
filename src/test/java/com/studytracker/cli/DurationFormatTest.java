package com.studytracker.cli;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class DurationFormatTest {

    @Test
    void minutesOnly() {
        assertEquals("45m", DurationFormat.of(45));
    }

    @Test
    void wholeHours() {
        assertEquals("2h", DurationFormat.of(120));
    }

    @Test
    void hoursAndMinutes() {
        assertEquals("2h 15m", DurationFormat.of(135));
    }

    @Test
    void zero() {
        assertEquals("0m", DurationFormat.of(0));
    }
}
