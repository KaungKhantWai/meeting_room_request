package com.fortune.meeting_room_request.dto.request;

import java.time.LocalDate;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.fortune.meeting_room_request.dto.employee.EmployeeResponse;
import com.fortune.meeting_room_request.dto.meetingroom.MeetingRoomSummaryResponse;
import com.fortune.meeting_room_request.entity.RequestStatus;
import com.fortune.meeting_room_request.entity.RoomRequest;

public record RoomRequestResponse(
        Long id,
        String employeeId,
        EmployeeResponse employee,
        String title,
        String department,
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime,
        Boolean hasProjector,
        Boolean hasWifi,
        Integer participants,
        String reason,
        String remark,
        RequestStatus status,
        MeetingRoomSummaryResponse room,
        String rejectionReason,
        String approvedBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static RoomRequestResponse from(RoomRequest r) {
        MeetingRoomSummaryResponse room =
                r.getRoom() == null ? null : MeetingRoomSummaryResponse.from(r.getRoom());
        return new RoomRequestResponse(
                r.getId(),
                r.getEmployeeId(),
                null,
                r.getTitle(),
                r.getDepartment(),
                r.getEventDate(),
                r.getStartTime(),
                r.getEndTime(),
                r.getHasProjector(),
                r.getHasWifi(),
                r.getParticipants(),
                r.getReason(),
                r.getRemark(),
                r.getStatus(),
                room,
                r.getRejectionReason(),
                r.getApprovedBy(),
                r.getCreatedAt(),
                r.getUpdatedAt());
    }

    /** Returns a copy with the resolved employee detail set. */
    public RoomRequestResponse withEmployee(EmployeeResponse employee) {
        return new RoomRequestResponse(
                id, employeeId, employee, title, department, date, startTime, endTime,
                hasProjector, hasWifi, participants, reason, remark, status, room,
                rejectionReason, approvedBy, createdAt, updatedAt);
    }
}