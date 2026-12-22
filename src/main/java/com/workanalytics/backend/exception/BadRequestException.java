package com.workanalytics.backend.exception;

/**
 * 400 — Bad request (business logic validation that @Valid doesn't cover).
 * E.g. assigning a task to user outside the project,
 *      progress > 100, employee assigning to someone else, etc.
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
