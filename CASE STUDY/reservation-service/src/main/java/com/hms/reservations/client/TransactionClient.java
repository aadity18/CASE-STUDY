package com.hms.reservations.client;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import lombok.Data;

@FeignClient(name = "transaction-service")
public interface TransactionClient {

	    @PostMapping("/api/bill/process")
	    Map<String, String> processBilling(@RequestBody BillingMessage billingMessage);
    
    @Data
    class BillingMessage {
        private Long reservationId;
        private Long guestId;
        private double totalAmount;

        public BillingMessage() {}

        public BillingMessage(Long reservationId, Long guestId, double totalAmount) {
            this.reservationId = reservationId;
            this.guestId = guestId;
            this.totalAmount = totalAmount;
        }

    }
}

