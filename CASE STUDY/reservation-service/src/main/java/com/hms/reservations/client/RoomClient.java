package com.hms.reservations.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import lombok.Data;

@FeignClient(name = "room-service")
public interface RoomClient {

    @GetMapping("/api/rooms")
    Room[] getAllRooms();

    @GetMapping("/api/rooms/{roomId}")
    Room getRoomById(@PathVariable("roomId") Long roomId);

    // Static inner class for Room DTO
    @Data
    class Room {
        private Long id;
        private String code;
        private String Type;
        private int numberOfChildren;
        private int numberOfAdults;
        private double rate;

        /**
         * Default constructor.
         * This constructor is intentionally empty.
         * It is required for frameworks (like Spring/Feign) that use reflection to instantiate objects.
         */
        public Room() {}
    }
}
