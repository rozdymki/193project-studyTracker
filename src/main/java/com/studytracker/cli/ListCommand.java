package com.studytracker.cli;

import com.studytracker.model.StudySession;
import com.studytracker.repository.RepositoryException;
import com.studytracker.service.StudyService;
import com.studytracker.service.Week;
import java.time.LocalDate;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Spec;

/** study list [--week] */
@Command(name = "list", mixinStandardHelpOptions = true, description = "List logged study sessions.")
public class ListCommand implements Callable<Integer> {

    @Spec
    CommandSpec spec;

    @Option(names = "--week", description = "Only show sessions from the current week (Monday to Sunday).")
    boolean week;

    private final StudyService service;

    public ListCommand(StudyService service) {
        this.service = service;
    }

    @Override
    public Integer call() {
        var out = spec.commandLine().getOut();
        var err = spec.commandLine().getErr();
        try {
            var today = LocalDate.now();
            var sessions = week ? service.listWeek(today) : service.listAll();

            if (week) {
                var range = Week.containing(today);
                out.println("Week of " + range.start() + " to " + range.end());
            } else {
                out.println("All sessions");
            }

            if (sessions.isEmpty()) {
                out.println(week ? "No sessions logged this week." : "No sessions logged yet.");
                return 0;
            }

            int courseWidth = "COURSE".length();
            for (var s : sessions) {
                courseWidth = Math.max(courseWidth, s.course().length());
            }

            var rowFormat = "%-4s %-10s  %-" + courseWidth + "s  %7s  %s%n";
            out.printf(rowFormat, "ID", "DATE", "COURSE", "MINUTES", "NOTE");
            for (var s : sessions) {
                out.printf(rowFormat, s.id(), s.date(), s.course(), s.minutes(), s.note());
            }

            int totalMinutes = sessions.stream().mapToInt(StudySession::minutes).sum();
            out.printf("Total: %s across %d session%s%n",
                    DurationFormat.of(totalMinutes), sessions.size(), sessions.size() == 1 ? "" : "s");
            return 0;
        } catch (RepositoryException e) {
            err.println("Error: " + e.getMessage());
            return 1;
        }
    }
}
