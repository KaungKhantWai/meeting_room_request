package com.fortune.meeting_room_request.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.fortune.meeting_room_request.dto.meetingroom.MeetingRoomRequest;
import com.fortune.meeting_room_request.dto.meetingroom.MeetingRoomResponse;
import com.fortune.meeting_room_request.service.MeetingRoomService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Admin-facing endpoints: manage meeting rooms (CRUD + soft delete).
 */
@RestController
@RequestMapping("/api/admin/rooms")
@RequiredArgsConstructor
public class AdminMeetingRoomController {

    private final MeetingRoomService roomService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MeetingRoomResponse create(@Valid @RequestBody MeetingRoomRequest request) {
        return roomService.createRoom(request);
    }

    @GetMapping
    public List<MeetingRoomResponse> list(@RequestParam(defaultValue = "false") boolean activeOnly) {
        return roomService.getAllRooms(activeOnly);
    }

    @GetMapping("/{id}")
    public MeetingRoomResponse get(@PathVariable Long id) {
        return roomService.getRoom(id);
    }

    @PutMapping("/{id}")
    public MeetingRoomResponse update(@PathVariable Long id,
                                      @Valid @RequestBody MeetingRoomRequest request) {
        return roomService.updateRoom(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        roomService.deleteRoom(id);
    }
}