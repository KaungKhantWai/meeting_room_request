package com.fortune.meeting_room_request.service;

import java.util.List;

import com.fortune.meeting_room_request.dto.employee.EmployeeResponse;

public interface EmployeeService {

    EmployeeResponse getEmployee(String employeeId);

    boolean employeeExists(String employeeId);

    List<EmployeeResponse> getAllEmployees();
}