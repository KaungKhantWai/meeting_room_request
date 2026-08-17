package com.fortune.meeting_room_request.dto.roomRequest.request;

import jakarta.validation.constraints.NotBlank;

public record RoomRequestRejectRequest(
        @NotBlank(message = "Rejection reason is required")
        String reason,

        @NotBlank(message = "Admin employee id is required")
        String approvedBy) {
}