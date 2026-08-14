package com.fortune.meeting_room_request.exception;

/**
 * Thrown for invalid business-state transitions or bad input that is not
 * covered by bean validation (e.g. endTime before startTime, approving a
 * REJECTED request). Mapped to HTTP 400 BAD REQUEST.
 */
public class InvalidRequestStateException extends RuntimeException {

    public InvalidRequestStateException(String message) {
        super(message);
    }
}