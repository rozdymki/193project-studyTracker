package com.studytracker.cli;

import com.studytracker.repository.RepositoryException;
import com.studytracker.service.StudyService;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Spec;

/** study stats --week */
@Command(name = "stats", mixinStandardHelpOptions = true,
        description = "Show study totals per course and per day for the current week.")
public class StatsCommand implements Callable<Integer> {

    @Spec
    CommandSpec spec;

    // Weekly stats are the only kind in version 1.0, so this flag is accepted
    // for clarity but changes nothing. Monthly stats are planned for 2.0.
    @Option(names = "--week", description = "Show the current week (Monday to Sunday). This is the default.")
    boolean week;

    private final StudyService service;

    public StatsCommand(StudyService service) {
        this.service = service;
    }

    @Override
    public Integer call() {
        var out = spec.commandLine().getOut();
        var err = spec.commandLine().getErr();
        try {
            var stats = service.weeklyStats(LocalDate.now());

            out.println("Week of " + stats.week().start() + " to " + stats.week().end());
            if (stats.sessionCount() == 0) {
                out.println("No sessions logged this week.");
                return 0;
            }
            out.println("Total: " + DurationFormat.of(stats.totalMinutes())
                    + " across " + stats.sessionCount()
                    + " session" + (stats.sessionCount() == 1 ? "" : "s"));

            int courseWidth = stats.minutesByCourse().keySet().stream()
                    .mapToInt(String::length).max().orElse(0);

            out.println();
            out.println("By course");
            stats.minutesByCourse().forEach((course, minutes) ->
                    out.printf("  %-" + courseWidth + "s  %s%n", course, DurationFormat.of(minutes)));

            out.println();
            out.println("By day");
            stats.minutesByDay().forEach((day, minutes) -> {
                var name = day.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
                out.printf("  %s %s  %s%n", name, day, DurationFormat.of(minutes));
            });
            return 0;
        } catch (RepositoryException e) {
            err.println("Error: " + e.getMessage());
            return 1;
        }
    }
}
