package com.fortune.meeting_room_request.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fortune.meeting_room_request.dto.roomRequest.request.RoomRequestApproveRequest;
import com.fortune.meeting_room_request.dto.roomRequest.request.RoomRequestCancelRequest;
import com.fortune.meeting_room_request.dto.roomRequest.request.RoomRequestRejectRequest;
import com.fortune.meeting_room_request.dto.roomRequest.response.RoomRequestResponse;
import com.fortune.meeting_room_request.entity.RequestStatus;
import com.fortune.meeting_room_request.service.RoomRequestService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Admin-facing endpoints: review, approve, reject and cancel requests.
 */
@RestController
@RequestMapping("/api/admin/requests")
@RequiredArgsConstructor
public class AdminRequestController {

    private final RoomRequestService requestService;

    @GetMapping
    public List<RoomRequestResponse> list(@RequestParam(required = false) RequestStatus status) {
        return requestService.getAllRequests(status);
    }

    @GetMapping("/{id}")
    public RoomRequestResponse get(@PathVariable Long id) {
        return requestService.getRequest(id);
    }

    @PostMapping("/{id}/approve")
    public RoomRequestResponse approve(@PathVariable Long id,
                                       @Valid @RequestBody RoomRequestApproveRequest request) {
        return requestService.approveRequest(id, request);
    }

    @PostMapping("/{id}/reject")
    public RoomRequestResponse reject(@PathVariable Long id,
                                      @Valid @RequestBody RoomRequestRejectRequest request) {
        return requestService.rejectRequest(id, request);
    }

    @PostMapping("/{id}/cancel")
    public RoomRequestResponse cancel(@PathVariable Long id,
                                      @Valid @RequestBody RoomRequestCancelRequest request) {
        return requestService.cancelAsAdmin(id, request);
    }
}