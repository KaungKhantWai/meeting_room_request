package com.fortune.meeting_room_request.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fortune.meeting_room_request.entity.MeetingRoom;

public interface MeetingRoomRepository extends JpaRepository<MeetingRoom, Long> {

    boolean existsByNameIgnoreCase(String name);

    Optional<MeetingRoom> findByNameIgnoreCase(String name);

    List<MeetingRoom> findByIsActiveTrueOrderByNameAsc();

    Optional<MeetingRoom> findByIdAndIsActiveTrue(Long id);
}