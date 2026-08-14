package com.fortune.meeting_room_request.dto.employee;

public record EmployeeResponse(
        String employeeId,
        String name,
        String email,
        String department,
        String role) {
}