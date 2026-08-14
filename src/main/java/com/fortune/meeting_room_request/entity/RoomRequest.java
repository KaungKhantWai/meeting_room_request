package com.fortune.meeting_room_request.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "room_requests",
        indexes = {
                @Index(name = "idx_rr_employee_status", columnList = "employee_id, status"),
                @Index(name = "idx_rr_room_status_time", columnList = "room_id, status, event_date, start_time, end_time")
        })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Decoupled employee reference - see class-level javadoc. */
    @Column(name = "employee_id", nullable = false, length = 40)
    private String employeeId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 100, nullable = false)
    private String department;

    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(name = "has_projector")
    private Boolean hasProjector;

    /** Number of participants expected in the meeting. */
    @Column(name = "participants")
    private Integer participants;

    /** Why the room is needed (business reason). */
    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(name = "has_wifi")
    private Boolean hasWifi;

    /** Optional free-text note, typically requesting a specific room by name. */
    @Column(columnDefinition = "TEXT")
    private String remark;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RequestStatus status;

    /** Assigned room - populated only upon approval (admin decision). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private MeetingRoom room;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    /** Employee id (usually an admin id, e.g. EMP-001) who decided / cancelled. */
    @Column(name = "approved_by", length = 40)
    private String approvedBy;

    /** Optimistic lock - prevents lost updates on concurrent state changes. */
    @Version
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        if (status == null) {
            status = RequestStatus.PENDING;
        }
        if (hasWifi == null) {
            hasWifi = false;
        }
        if (hasProjector == null) {
            hasProjector = false;
        }
        if (participants == null) {
            participants = 0;
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}