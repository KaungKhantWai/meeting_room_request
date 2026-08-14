package com.fortune.meeting_room_request.dto.meetingroom;

import com.fortune.meeting_room_request.entity.MeetingRoom;

public record MeetingRoomSummaryResponse(
        Long id,
        String name,
        String location,
        Integer capacity) {

    public static MeetingRoomSummaryResponse from(MeetingRoom room) {
        return new MeetingRoomSummaryResponse(
                room.getId(), room.getName(), room.getLocation(), room.getCapacity());
    }
}