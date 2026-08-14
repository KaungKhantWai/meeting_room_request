package com.fortune.meeting_room_request.exception;

/**
 * Thrown when a requested resource (meeting room, request, employee) does not
 * exist. Mapped to HTTP 404 NOT FOUND.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resource, Object id) {
        super("%s not found with id=%s".formatted(resource, id));
    }
}