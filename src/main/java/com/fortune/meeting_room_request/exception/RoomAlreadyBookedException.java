package com.fortune.meeting_room_request.exception;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;


public class RoomAlreadyBookedException extends RuntimeException {

    public RoomAlreadyBookedException(String message) {
        super(message);
    }

    public RoomAlreadyBookedException(Long roomId, LocalDate eventDate, LocalTime startTime, LocalTime endTime) {
        super("Room id=%s is already booked for the requested slot [%s - %s]".formatted(roomId, startTime, endTime));
    }
}