package com.studytracker.cli;

import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Spec;
import com.studytracker.service.StudyService;
import picocli.CommandLine;

/** Root command. Running "study" with no subcommand just prints the help text. */
@Command(
        name = "study",
        mixinStandardHelpOptions = true,
        version = "StudyTracker 0.1.0",
        description = "Log study sessions and see where your hours go each week.")
public class StudyTracker implements Runnable {

    @Spec
    CommandSpec spec;

    @Override
    public void run() {
        spec.commandLine().usage(spec.commandLine().getOut());
    }

    /** Builds the full command tree. Each new subcommand gets registered here. */
    public static CommandLine commandLine(StudyService service) {
        return new CommandLine(new StudyTracker())
                .addSubcommand(new LogCommand(service));
    }
}
