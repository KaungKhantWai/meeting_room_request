package com.fortune.meeting_room_request.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        List<MockEmployee> mockEmployees,
        boolean seedDataEnabled) {

    public record MockEmployee(
            String employeeId,
            String name,
            String email,
            String department,
            String role) {
    }
}