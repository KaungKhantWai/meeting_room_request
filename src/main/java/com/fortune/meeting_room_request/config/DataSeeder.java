package com.fortune.meeting_room_request.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fortune.meeting_room_request.entity.MeetingRoom;
import com.fortune.meeting_room_request.repository.MeetingRoomRepository;

import lombok.RequiredArgsConstructor;


@Component
@Order(1)
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final MeetingRoomRepository roomRepository;
    private final AppProperties properties;

    @Override
    @Transactional
    public void run(String... args) {
        if (!properties.seedDataEnabled() || roomRepository.count() > 0) {
            return;
        }
        roomRepository.saveAll(List.of(
                MeetingRoom.builder()
                        .name("Boardroom A")
                        .capacity(20)
                        .location("1F - East Wing")
                        .hasWifi(true)
                        .hasProjector(true)
                        .build(),
                MeetingRoom.builder()
                        .name("Innovation Lab")
                        .capacity(8)
                        .location("2F - North Wing")
                        .hasWifi(true)
                        .hasProjector(false)
                        .build(),
                MeetingRoom.builder()
                        .name("Quiet Corner")
                        .capacity(4)
                        .location("3F - West Wing")
                        .hasWifi(true)
                        .hasProjector(false)
                        .build()));
    }
}