package com.studytracker.cli;

import com.studytracker.repository.RepositoryException;
import com.studytracker.service.StudyService;
import java.time.LocalDate;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

/** study log "Calc 2" 90 --note "series review" --date 2026-11-28 */
@Command(name = "log", mixinStandardHelpOptions = true, description = "Log a study session.")
public class LogCommand implements Callable<Integer> {

    @Spec
    CommandSpec spec;

    @Parameters(index = "0", paramLabel = "COURSE", description = "Course or subject studied.")
    String course;

    @Parameters(index = "1", paramLabel = "MINUTES", description = "Length of the session in minutes.")
    int minutes;

    @Option(names = "--note", description = "Optional note about the session.")
    String note = "";

    @Option(names = "--date", paramLabel = "YYYY-MM-DD", description = "Date of the session. Defaults to today.")
    LocalDate date;

    private final StudyService service;

    public LogCommand(StudyService service) {
        this.service = service;
    }

    @Override
    public Integer call() {
        var out = spec.commandLine().getOut();
        var err = spec.commandLine().getErr();
        try {
            var when = (date == null) ? LocalDate.now() : date;
            var session = service.log(course, minutes, when, note);
            out.printf("Logged %d min of %s on %s (session #%d).%n",
                    session.minutes(), session.course(), session.date(), session.id());
            return 0;
        } catch (IllegalArgumentException | RepositoryException e) {
            err.println("Error: " + e.getMessage());
            return 1;
        }
    }
}
