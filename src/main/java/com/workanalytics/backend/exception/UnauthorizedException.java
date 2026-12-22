package com.workanalytics.backend.exception;

/**
 * 401 — Not authenticated or bad credentials.
 */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
