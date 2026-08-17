package com.fortune.meeting_room_request.dto.roomRequest.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;


public record RoomRequestApproveRequest(
        @NotNull(message = "Room id is required")
        Long roomId,

        @NotBlank(message = "Admin employee id is required")
        String approvedBy) {
}