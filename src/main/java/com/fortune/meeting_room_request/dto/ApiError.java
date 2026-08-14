package com.fortune.meeting_room_request.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, List<String>> fieldErrors) {

    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(LocalDateTime.now(), status, error, message, path, Map.of());
    }

    public static ApiError withFieldErrors(int status, String error, String message, String path,
                                           Map<String, List<String>> fieldErrors) {
        return new ApiError(LocalDateTime.now(), status, error, message, path, fieldErrors);
    }
}