package com.hms.transactions.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "reservation-service")
public interface ReservationClient {

    @PostMapping("/api/reservations/{id}/notify")
    String sendReservationConfirmation(@PathVariable("id") Long reservationId);
}