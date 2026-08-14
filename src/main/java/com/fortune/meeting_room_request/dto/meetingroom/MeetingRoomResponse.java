package com.fortune.meeting_room_request.dto.meetingroom;

import java.time.LocalDateTime;

import com.fortune.meeting_room_request.entity.MeetingRoom;

public record MeetingRoomResponse(
        Long id,
        String name,
        Integer capacity,
        String location,
        Boolean hasWifi,
        Boolean hasProjector,
        Boolean isActive,
        LocalDateTime createdAt) {

    public static MeetingRoomResponse from(MeetingRoom room) {
        return new MeetingRoomResponse(
                room.getId(),
                room.getName(),
                room.getCapacity(),
                room.getLocation(),
                room.getHasWifi(),
                room.getHasProjector(),
                room.getIsActive(),
                room.getCreatedAt());
    }
}