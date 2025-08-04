package com.hms.reservations.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String code;
    private String checkInDate;
    private String checkOutDate;
    private int numberOfChildren;
    private int numberOfAdults;
    private int numberOfNights;
    private String status;
    private Long guestId;
    private Long roomId;

    public Reservation() {}

    public Reservation(Long id, String code, String checkInDate, String checkOutDate, int numberOfChildren, int numberOfAdults, int numberOfNights, String status, Long guestId, Long roomId) {
        this.id = id;
        this.code = code;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.numberOfChildren = numberOfChildren;
        this.numberOfAdults = numberOfAdults;
        this.numberOfNights = numberOfNights;
        this.status = status;
        this.guestId = guestId;
        this.roomId = roomId;
    }
    
}