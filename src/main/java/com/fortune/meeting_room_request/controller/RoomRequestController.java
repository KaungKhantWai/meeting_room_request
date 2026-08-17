package com.fortune.meeting_room_request.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.fortune.meeting_room_request.dto.roomRequest.request.RoomRequestCreateRequest;
import com.fortune.meeting_room_request.dto.roomRequest.response.RoomRequestResponse;
import com.fortune.meeting_room_request.service.RoomRequestService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
public class RoomRequestController {

    private final RoomRequestService requestService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomRequestResponse create(@Valid @RequestBody RoomRequestCreateRequest request) {
        return requestService.createRequest(request);
    }

    @GetMapping("/my")
    public List<RoomRequestResponse> myRequests(@RequestParam String employeeId) {
        return requestService.getMyRequests(employeeId);
    }

    @GetMapping("/{id}")
    public RoomRequestResponse getById(@PathVariable Long id) {
        return requestService.getRequest(id);
    }

    @PostMapping("/{id}/cancel")
    public RoomRequestResponse cancel(@PathVariable Long id, @RequestParam String employeeId) {
        return requestService.cancelOwnRequest(id, employeeId);
    }
}