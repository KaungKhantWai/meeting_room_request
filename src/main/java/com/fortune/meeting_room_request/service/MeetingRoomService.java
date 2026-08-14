package com.fortune.meeting_room_request.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fortune.meeting_room_request.dto.meetingroom.MeetingRoomRequest;
import com.fortune.meeting_room_request.dto.meetingroom.MeetingRoomResponse;
import com.fortune.meeting_room_request.entity.MeetingRoom;
import com.fortune.meeting_room_request.exception.InvalidRequestStateException;
import com.fortune.meeting_room_request.exception.ResourceNotFoundException;
import com.fortune.meeting_room_request.repository.MeetingRoomRepository;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class MeetingRoomService {

    private final MeetingRoomRepository roomRepository;

    @Transactional
    public MeetingRoomResponse createRoom(MeetingRoomRequest request) {
        String name = request.name().trim();
        if (roomRepository.existsByNameIgnoreCase(name)) {
            throw new InvalidRequestStateException("A meeting room named '%s' already exists".formatted(name));
        }
        MeetingRoom room = MeetingRoom.builder()
                .name(name)
                .capacity(request.capacity())
                .location(request.location())
                .hasWifi(Boolean.TRUE.equals(request.hasWifi()))
                .hasProjector(Boolean.TRUE.equals(request.hasProjector()))
                .isActive(request.isActive() == null || request.isActive())
                .build();
        return MeetingRoomResponse.from(roomRepository.save(room));
    }

    @Transactional(readOnly = true)
    public List<MeetingRoomResponse> getAllRooms(boolean activeOnly) {
        List<MeetingRoom> rooms = activeOnly
                ? roomRepository.findByIsActiveTrueOrderByNameAsc()
                : roomRepository.findAll();
        return rooms.stream()
                .sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName()))
                .map(MeetingRoomResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public MeetingRoomResponse getRoom(Long id) {
        return MeetingRoomResponse.from(getRoomEntity(id));
    }

    @Transactional
    public MeetingRoomResponse updateRoom(Long id, MeetingRoomRequest request) {
        MeetingRoom room = getRoomEntity(id);
        String name = request.name().trim();
        roomRepository.findByNameIgnoreCase(name)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new InvalidRequestStateException(
                            "A meeting room named '%s' already exists".formatted(name));
                });
        room.setName(name);
        room.setCapacity(request.capacity());
        room.setLocation(request.location());
        room.setHasWifi(Boolean.TRUE.equals(request.hasWifi()));
        room.setHasProjector(Boolean.TRUE.equals(request.hasProjector()));
        room.setIsActive(request.isActive() == null || request.isActive());
        return MeetingRoomResponse.from(roomRepository.save(room));
    }

    /** Soft delete - marks the room inactive so it can no longer be assigned. */
    @Transactional
    public void deleteRoom(Long id) {
        MeetingRoom room = getRoomEntity(id);
        if (Boolean.TRUE.equals(room.getIsActive())) {
            room.setIsActive(false);
            roomRepository.save(room);
        }
    }

    @Transactional(readOnly = true)
    public MeetingRoom getActiveRoomEntity(Long id) {
        return roomRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Active MeetingRoom", id));
    }

    private MeetingRoom getRoomEntity(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MeetingRoom", id));
    }
}