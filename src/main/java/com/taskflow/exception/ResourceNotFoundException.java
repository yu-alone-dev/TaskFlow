package com.taskflow.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException byId(String resource, Long id) {
        return new ResourceNotFoundException(resource + " not found with id: " + id);
    }

    public static ResourceNotFoundException byField(String resource, String value) {
        return new ResourceNotFoundException(resource + " not found with value: " + value);
    }
}