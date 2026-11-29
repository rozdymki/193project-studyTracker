package com.studytracker;

import com.studytracker.cli.StudyTracker;
import com.studytracker.repository.SessionRepository;
import com.studytracker.service.StudyService;

public class Main {

    public static void main(String[] args) {
        var service = new StudyService(SessionRepository.atDefaultLocation());
        int exitCode = StudyTracker.commandLine(service).execute(args);
        System.exit(exitCode);
    }
}
