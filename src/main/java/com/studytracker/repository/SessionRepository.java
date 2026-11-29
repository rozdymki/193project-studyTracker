package com.studytracker.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.studytracker.model.StudySession;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * loads and saves study sessions as JSON in a single file
 *
 * the default location is ~/.studytracker/sessions.json tests pass in a
 * temporary path instead so they never touch real user data
 */
public class SessionRepository {

    private final Path file;
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT);

    public SessionRepository(Path file) {
        this.file = file;
    }

    /** repository using the standard file in the user home directory */
    public static SessionRepository atDefaultLocation() {
        var home = Path.of(System.getProperty("user.home"));
        return new SessionRepository(home.resolve(".studytracker").resolve("sessions.json"));
    }

    /** return every saved session a missing or empty file means no sessions yet */
    public List<StudySession> loadAll() {
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try {
            if (Files.size(file) == 0) {
                return new ArrayList<>();
            }
            return mapper.readValue(file.toFile(), new TypeReference<ArrayList<StudySession>>() {});
        } catch (IOException e) {
            throw new RepositoryException(
                    "Could not read sessions from " + file + ". The file may be corrupted.", e);
        }
    }

    /** replaces the files contents with the given sessions */
    public void saveAll(List<StudySession> sessions) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());

            // write to a temp file first then swap it in so a crash midwrite
            // cant leave half-written sessions file behind
            var temp = file.resolveSibling(file.getFileName() + ".tmp");
            mapper.writeValue(temp.toFile(), sessions);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RepositoryException("Could not save sessions to " + file + ".", e);
        }
    }

    /** adds one session to the end of the saved list */
    public void add(StudySession session) {
        var sessions = loadAll();
        sessions.add(session);
        saveAll(sessions);
    }

    /** the id the next new session should use one more than the current highest */
    public int nextId() {
        return loadAll().stream().mapToInt(StudySession::id).max().orElse(0) + 1;
    }
}
