package com.fortune.meeting_room_request.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.fortune.meeting_room_request.entity.RequestStatus;
import com.fortune.meeting_room_request.entity.RoomRequest;

public interface RoomRequestRepository extends JpaRepository<RoomRequest, Long> {

    @Query("""
            SELECT COUNT(r) > 0
            FROM RoomRequest r
            WHERE r.status = :status
              AND r.room.id = :roomId
              AND r.eventDate = :eventDate
              AND (:excludeRequestId IS NULL OR r.id <> :excludeRequestId)
              AND r.startTime < :endTime
              AND r.endTime > :startTime
            """)
    boolean hasOverlappingApprovedBooking(@Param("roomId") Long roomId,
                                          @Param("eventDate") LocalDate eventDate,
                                          @Param("startTime") LocalTime startTime,
                                          @Param("endTime") LocalTime endTime,
                                          @Param("status") RequestStatus status,
                                          @Param("excludeRequestId") Long excludeRequestId);

    List<RoomRequest> findByEmployeeIdOrderByCreatedAtDesc(String employeeId);

    List<RoomRequest> findByStatusOrderByCreatedAtDesc(RequestStatus status);

    List<RoomRequest> findAllByOrderByCreatedAtDesc();

    List<RoomRequest> findByRoomIdAndStatus(Long roomId, RequestStatus status);
}