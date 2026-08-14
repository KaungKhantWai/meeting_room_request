package com.fortune.meeting_room_request;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class MeetingRoomRequestApplication {

	public static void main(String[] args) {
		SpringApplication.run(MeetingRoomRequestApplication.class, args);
	}

}
