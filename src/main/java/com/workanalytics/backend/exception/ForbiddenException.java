package com.workanalytics.backend.exception;

/**
 * 403 — Authenticated but not authorized (wrong role / not owner).
 */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
