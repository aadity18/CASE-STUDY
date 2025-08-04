package com.hms.transactions.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bills")
public class Bill {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String code; // Auto-generated (e.g., BILL-0001)
    
    @Column(nullable = false)
    private Long reservationId;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal baseAmount; // Room charges before tax
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal taxAmount; // Calculated tax
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount; // base + tax
    
    @Column(nullable = false)
    private String status = "UNPAID"; // UNPAID/PAID/REFUNDED
    
    private String razorpayOrderId; // From Razorpay when creating order
    private String razorpayPaymentId; // From Razorpay after successful payment
    private LocalDateTime paymentDate;
    
    @Column(updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // Constructors
    public Bill() {}

    public Bill(Long reservationId, BigDecimal baseAmount, BigDecimal taxAmount) {
        this.reservationId = reservationId;
        this.baseAmount = baseAmount;
        this.taxAmount = taxAmount;
        this.totalAmount = baseAmount.add(taxAmount);
    }

    // Getters and Setters
    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }
    public BigDecimal getBaseAmount() { return baseAmount; }
    public void setBaseAmount(BigDecimal baseAmount) { 
        this.baseAmount = baseAmount;
        recalculateTotal();
    }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal taxAmount) { 
        this.taxAmount = taxAmount;
        recalculateTotal();
    }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRazorpayOrderId() { return razorpayOrderId; }
    public void setRazorpayOrderId(String razorpayOrderId) { this.razorpayOrderId = razorpayOrderId; }
    public String getRazorpayPaymentId() { return razorpayPaymentId; }
    public void setRazorpayPaymentId(String razorpayPaymentId) { this.razorpayPaymentId = razorpayPaymentId; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Helper method
    private void recalculateTotal() {
        if (baseAmount != null && taxAmount != null) {
            this.totalAmount = baseAmount.add(taxAmount);
        }
    }
}