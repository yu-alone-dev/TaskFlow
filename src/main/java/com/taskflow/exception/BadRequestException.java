package com.taskflow.exception;

public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }

    public BadRequestException(String field, String value) {
        super("Invalid " + field + ": " + value);
    }

    // ==================== Фабрики ====================

    public static BadRequestException empty(String field) {
        return new BadRequestException(field + " must not be empty");
    }

    public static BadRequestException length(String field, int min, int max) {
        if (max == Integer.MAX_VALUE) {
            return new BadRequestException(field + " must be at least " + min + " characters");
        }
        if (min == 0) {
            return new BadRequestException(field + " must not exceed " + max + " characters");
        }
        return new BadRequestException(field + " must be between " + min + " and " + max + " characters");
    }

    public static BadRequestException invalidFormat(String field, String expected) {
        return new BadRequestException("Invalid " + field + " format, expected: " + expected);
    }

    public static BadRequestException accessDenied(String reason) {
        return new BadRequestException("Access denied: " + reason);
    }
}