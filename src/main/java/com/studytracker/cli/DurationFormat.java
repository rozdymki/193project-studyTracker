package com.studytracker.cli;

/** Turns a number of minutes into short text like "2h 15m". */
public final class DurationFormat {

    private DurationFormat() {}

    public static String of(int minutes) {
        int hours = minutes / 60;
        int rest = minutes % 60;
        if (hours == 0) {
            return rest + "m";
        }
        if (rest == 0) {
            return hours + "h";
        }
        return hours + "h " + rest + "m";
    }
}
