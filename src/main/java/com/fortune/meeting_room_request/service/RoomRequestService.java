package com.fortune.meeting_room_request.service;

import java.util.List;

import com.fortune.meeting_room_request.repository.MeetingRoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.fortune.meeting_room_request.dto.employee.EmployeeResponse;
import com.fortune.meeting_room_request.dto.roomRequest.request.RoomRequestApproveRequest;
import com.fortune.meeting_room_request.dto.roomRequest.request.RoomRequestCancelRequest;
import com.fortune.meeting_room_request.dto.roomRequest.request.RoomRequestCreateRequest;
import com.fortune.meeting_room_request.dto.roomRequest.request.RoomRequestRejectRequest;
import com.fortune.meeting_room_request.dto.roomRequest.response.RoomRequestResponse;
import com.fortune.meeting_room_request.entity.MeetingRoom;
import com.fortune.meeting_room_request.entity.RequestStatus;
import com.fortune.meeting_room_request.entity.RequestRoom;
import com.fortune.meeting_room_request.exception.InvalidRequestStateException;
import com.fortune.meeting_room_request.exception.ResourceNotFoundException;
import com.fortune.meeting_room_request.exception.RoomAlreadyBookedException;
import com.fortune.meeting_room_request.repository.RoomRequestRepository;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class RoomRequestService {

    private final RoomRequestRepository requestRepository;
    private final MeetingRoomService meetingRoomService;
    private final EmployeeService employeeService;
    private final MeetingRoomRepository meetingRoomRepository;

    // ---------------------------------------------------------------------
    // User-facing
    // ---------------------------------------------------------------------

    @Transactional
    public RoomRequestResponse createRequest(RoomRequestCreateRequest request) {
        employeeService.getEmployee(request.employeeId());
        validateTimeRange(request.date(), request.startTime(), request.endTime());
        MeetingRoom room = meetingRoomRepository.findById(request.roomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room", request.roomId()));

        boolean isOverlapped = requestRepository.hasOverlappingApprovedBooking(
                room.getId(),
                request.date(),
                request.startTime(),
                request.endTime(),
                RequestStatus.APPROVED,
                null
        );

        if (isOverlapped) {
            throw new RoomAlreadyBookedException(room.getId(), request.date(), request.startTime(), request.endTime());
        }

        RequestRoom entity = RequestRoom.builder()
                .room(room)
                .employeeId(request.employeeId().trim())
                .title(request.title().trim())
                .department(request.department())
                .eventDate(request.date())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .hasProjector(request.hasProjector())
                .hasWifi(request.hasWifi())
                .participants(request.participants())
                .reason(request.reason())
                .remark(request.remark())
                .status(RequestStatus.PENDING)
                .build();
        return toResponse(requestRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<RoomRequestResponse> getMyRequests(String employeeId) {
        return requestRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId.trim())
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RoomRequestResponse getRequest(Long requestId) {
        return toResponse(getEntity(requestId));
    }


    @Transactional
    public RoomRequestResponse cancelOwnRequest(Long requestId, String employeeId) {
        RequestRoom request = getEntity(requestId);
        if (!request.getEmployeeId().trim().equalsIgnoreCase(employeeId.trim())) {
            throw new InvalidRequestStateException(
                    "Only the requesting employee can cancel this request");
        }
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new InvalidRequestStateException(
                    "Only PENDING requests can be cancelled by the requester (current status: %s)"
                            .formatted(request.getStatus()));
        }
        request.setStatus(RequestStatus.CANCELLED);
        return toResponse(requestRepository.save(request));
    }

    // ---------------------------------------------------------------------
    // Admin-facing
    // ---------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<RoomRequestResponse> getAllRequests(RequestStatus status) {
        List<RequestRoom> requests = status == null
                ? requestRepository.findAllByOrderByCreatedAtDesc()
                : requestRepository.findByStatusOrderByCreatedAtDesc(status);
        return requests.stream().map(this::toResponse).toList();
    }

    @Transactional
    public RoomRequestResponse approveRequest(Long requestId, RoomRequestApproveRequest request) {
        RequestRoom entity = getEntity(requestId);

        if (entity.getStatus() != RequestStatus.PENDING) {
            throw new InvalidRequestStateException(
                    "Only PENDING requests can be approved (current status: %s)"
                            .formatted(entity.getStatus()));
        }
        employeeService.getEmployee(request.approvedBy());

        Long targetRoomId = (request.roomId() != null) ? request.roomId() : entity.getRoom().getId();
        MeetingRoom room = meetingRoomService.getActiveRoomEntity(request.roomId());

        if (requestRepository.hasOverlappingApprovedBooking(
                room.getId(),
                entity.getEventDate(),
                entity.getStartTime(),
                entity.getEndTime(),
                RequestStatus.APPROVED,
                entity.getId())) {
            throw new RoomAlreadyBookedException(room.getId(), entity.getEventDate(), entity.getStartTime(), entity.getEndTime());
        }

        entity.setRoom(room);
        entity.setStatus(RequestStatus.APPROVED);
        entity.setApprovedBy(request.approvedBy().trim());
        entity.setRejectionReason(null);
        return toResponse(requestRepository.save(entity));
    }

    @Transactional
    public RoomRequestResponse rejectRequest(Long requestId, RoomRequestRejectRequest request) {
        RequestRoom entity = getEntity(requestId);

        if (entity.getStatus() != RequestStatus.PENDING) {
            throw new InvalidRequestStateException(
                    "Only PENDING requests can be rejected (current status: %s)"
                            .formatted(entity.getStatus()));
        }
        employeeService.getEmployee(request.approvedBy());

        entity.setStatus(RequestStatus.REJECTED);
        entity.setRejectionReason(request.reason().trim());
        entity.setApprovedBy(request.approvedBy().trim());
        entity.setRoom(null);
        return toResponse(requestRepository.save(entity));
    }

    @Transactional
    public RoomRequestResponse cancelAsAdmin(Long requestId, RoomRequestCancelRequest request) {
        RequestRoom entity = getEntity(requestId);

        if (entity.getStatus() == RequestStatus.REJECTED || entity.getStatus() == RequestStatus.CANCELLED) {
            throw new InvalidRequestStateException(
                    "Request is already in a final state (%s)".formatted(entity.getStatus()));
        }
        employeeService.getEmployee(request.cancelledBy());

        entity.setStatus(RequestStatus.CANCELLED);
        entity.setApprovedBy(request.cancelledBy().trim());
        entity.setRejectionReason(null);
        return toResponse(requestRepository.save(entity));
    }

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    private RequestRoom getEntity(Long requestId) {
        return requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("RoomRequest", requestId));
    }

    private void validateTimeRange(java.time.LocalDate date, java.time.LocalTime start, java.time.LocalTime end) {
        if (start == null || end == null) {
            return; // presence is enforced by bean validation on the DTO
        }
        if (!end.isAfter(start)) {
            throw new InvalidRequestStateException("endTime must be after startTime");
        }
    }

    private RoomRequestResponse toResponse(RequestRoom request) {
        EmployeeResponse employee = employeeOrNull(request.getEmployeeId());
        return RoomRequestResponse.from(request).withEmployee(employee);
    }

    private EmployeeResponse employeeOrNull(String employeeId) {
        if (!StringUtils.hasText(employeeId)) {
            return null;
        }
        try {
            return employeeService.getEmployee(employeeId);
        } catch (ResourceNotFoundException ex) {
            return null;
        }
    }
}