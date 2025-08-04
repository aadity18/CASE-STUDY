package com.hms.reservations.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import lombok.Data;

@FeignClient(name = "guest-service")
public interface GuestClient {

    @GetMapping("/api/guests/get/{guestId}")
    Guest getGuestById(@PathVariable("guestId") Long guestId);

    // Static inner class for Guest entity
    @Data
    class Guest {
        private Long id;
        private String name;
        private String email;
        private String phoneNumber;

        /**
         * Default constructor.
         * This constructor is intentionally empty.
         * It is required for frameworks (like Spring/Feign) that use reflection to instantiate objects.
         */
        public Guest() {}

    }
}
