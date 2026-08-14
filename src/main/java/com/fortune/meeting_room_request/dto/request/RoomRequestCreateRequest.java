package com.fortune.meeting_room_request.dto.request;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;

public record RoomRequestCreateRequest(
        @NotNull(message = "Meeting room ID is required")
        Long roomId,

        @NotBlank(message = "Employee id is required")
        @Size(max = 40, message = "Employee id must not exceed 40 characters")
        String employeeId,

        @NotBlank(message = "Meeting title is required")
        @Size(max = 200, message = "Title must not exceed 200 characters")
        String title,

        @Size(max = 100, message = "Department must not exceed 100 characters")
        String department,

        @NotNull(message = "Event date is required")
        @FutureOrPresent(message = "Event date must be in the future")
        LocalDate date,

        @JsonFormat(pattern = "h:mm a", locale = "en_US")
        @NotNull(message = "Start time is required")
        LocalTime startTime,

        @JsonFormat(pattern = "h:mm a", locale = "en_US")
        @NotNull(message = "End time is required")
        LocalTime endTime,

        Boolean hasProjector,

        @Min(value = 1, message = "Participants must be at least 1")
        Integer participants,

        @NotBlank(message = "Reason is required")
        String reason,

        Boolean hasWifi,

        String remark) {
}