package com.workanalytics.backend.exception;

/**
 * 409 — Conflict (duplicate email, already a member, already watched, etc.)
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
