package com.hms.transactions.dto;

public class BillingMessage {
    private Long reservationId;
    private Long guestId;
    private double totalAmount;
 //   private double discountAmount; // New field

    public BillingMessage() {}

    public BillingMessage(Long reservationId, Long guestId, double totalAmount) {
        this.reservationId = reservationId;
        this.guestId = guestId;
        this.totalAmount = totalAmount;
    }

    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }

    public Long getGuestId() { return guestId; }
    public void setGuestId(Long guestId) { this.guestId = guestId; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

}