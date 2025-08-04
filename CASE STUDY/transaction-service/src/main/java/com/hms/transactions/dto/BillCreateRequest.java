package com.hms.transactions.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public class BillCreateRequest {

    @NotNull(message = "Reservation ID is required")
    private Long reservationId;

    @NotNull(message = "Base amount is required")
    @Positive(message = "Base amount must be positive")
    private BigDecimal baseAmount;

    // Constructors
    public BillCreateRequest() {}

    public BillCreateRequest(Long reservationId, BigDecimal baseAmount) {
        this.reservationId = reservationId;
        this.baseAmount = baseAmount;
    }

    // Getters and Setters
    public Long getReservationId() {
        return reservationId;
    }

    public void setReservationId(Long reservationId) {
        this.reservationId = reservationId;
    }

    public BigDecimal getBaseAmount() {
        return baseAmount;
    }

    public void setBaseAmount(BigDecimal baseAmount) {
        this.baseAmount = baseAmount;
    }
}