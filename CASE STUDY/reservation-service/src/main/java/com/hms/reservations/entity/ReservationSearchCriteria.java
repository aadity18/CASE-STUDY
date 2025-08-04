package com.hms.reservations.entity;

import lombok.Data;

@Data
public class ReservationSearchCriteria {
    private String checkIn;
    private String checkOut;
    private int numberOfChildren;
    private int numberOfAdults;

    // Default constructor
    public ReservationSearchCriteria() {
        // This constructor is intentionally empty.
        // It is required for frameworks (like Spring) that use reflection to instantiate objects.
    }
}
