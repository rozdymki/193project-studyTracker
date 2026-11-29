package com.studytracker.repository;

/** thrown when the sessions file cannot be read or written */
public class RepositoryException extends RuntimeException {

    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
