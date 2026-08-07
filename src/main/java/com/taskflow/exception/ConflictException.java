package com.taskflow.exception;

public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }

    public ConflictException(String resource, String field, String value) {
        super(resource + " already exists with " + field + ": " + value);
    }

    // ==================== Фабрики ====================

    public static ConflictException alreadyExists(String resource, String field, String value) {
        return new ConflictException(resource, field, value);
    }
}