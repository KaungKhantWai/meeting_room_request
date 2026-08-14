package com.fortune.meeting_room_request.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RoomRequestCancelRequest(
        @NotBlank(message = "Admin employee id is required")
        String cancelledBy) {
}