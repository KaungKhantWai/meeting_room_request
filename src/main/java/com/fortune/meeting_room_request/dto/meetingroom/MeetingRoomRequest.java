package com.fortune.meeting_room_request.dto.meetingroom;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MeetingRoomRequest(
        @NotBlank(message = "Room name is required")
        String name,

        @NotNull(message = "Capacity is required")
        @Min(value = 1, message = "Capacity must be at least 1")
        Integer capacity,

        String location,

        Boolean hasWifi,

        Boolean hasProjector,

        Boolean isActive) {
}