package com.fortune.meeting_room_request.service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.fortune.meeting_room_request.config.AppProperties;
import com.fortune.meeting_room_request.dto.employee.EmployeeResponse;
import com.fortune.meeting_room_request.exception.ResourceNotFoundException;


@Service
public class MockEmployeeServiceImpl implements EmployeeService {

    private final Map<String, EmployeeResponse> directory = new ConcurrentHashMap<>();

    public MockEmployeeServiceImpl(AppProperties properties) {
        if (properties.mockEmployees() != null) {
            properties.mockEmployees().forEach(e ->
                    directory.put(normalize(e.employeeId()), toEmployee(e)));
        }
    }

    private static EmployeeResponse toEmployee(AppProperties.MockEmployee e) {
        return new EmployeeResponse(e.employeeId(), e.name(), e.email(), e.department(), e.role());
    }

    @Override
    public EmployeeResponse getEmployee(String employeeId) {
        EmployeeResponse employee = directory.get(normalize(employeeId));
        if (employee == null) {
            throw new ResourceNotFoundException("Employee", employeeId);
        }
        return employee;
    }

    @Override
    public boolean employeeExists(String employeeId) {
        return directory.containsKey(normalize(employeeId));
    }

    @Override
    public List<EmployeeResponse> getAllEmployees() {
        return List.copyOf(directory.values());
    }

    private static String normalize(String employeeId) {
        return employeeId == null ? "" : employeeId.trim().toUpperCase();
    }
}