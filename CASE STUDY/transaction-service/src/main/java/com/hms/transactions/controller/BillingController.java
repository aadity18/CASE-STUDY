package com.hms.transactions.controller;

import com.hms.transactions.dto.BillCreateRequest;
import com.hms.transactions.entity.Bill;
import com.hms.transactions.exception.BillNotFoundException;
import com.hms.transactions.service.BillingService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bills")
public class BillingController {

    private static final Logger logger = LoggerFactory.getLogger(BillingController.class);

    private final BillingService billingService;

    @Autowired
    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    @PostMapping("/create")
    public ResponseEntity<Bill> createBill(@Valid @RequestBody BillCreateRequest request) {
        logger.info("Received bill creation request: reservationId={}, baseAmount={}",
                request.getReservationId(), request.getBaseAmount());
        try {
            Bill bill = billingService.createBill(request.getReservationId(), request.getBaseAmount());
            return ResponseEntity.ok(bill);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid input for bill creation: {}", e.getMessage());
            return ResponseEntity.badRequest().body(null);
        } catch (Exception e) {
            logger.error("Failed to create bill: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(null);
        }
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<String> initiatePayment(@PathVariable Long id) {
        logger.info("Initiating payment for bill ID: {}", id);
        try {
            Bill bill = billingService.getBillById(id);
            String razorpayOrderId = billingService.initiatePayment(bill);
            return ResponseEntity.ok(razorpayOrderId);
        } catch (Exception e) {
            logger.error("Payment initiation failed for bill ID: {}. Error: {}", id, e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body("Payment initiation failed: " + e.getMessage());
        }
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(
            @RequestParam("razorpay_payment_id") String razorpayPaymentId,
            @RequestParam("razorpay_order_id") String razorpayOrderId) {
        logger.info("Processing webhook for payment ID: {}, order ID: {}", 
                razorpayPaymentId, razorpayOrderId);
        try {
            billingService.confirmPayment(razorpayPaymentId, razorpayOrderId);
            return ResponseEntity.ok("Payment processed successfully");
        } catch (Exception e) {
            logger.error("Webhook processing failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body("Webhook processing failed: " + e.getMessage());
        }
    }


    @GetMapping("/{id}")
    public ResponseEntity<Bill> getBill(@PathVariable Long id) {
        logger.info("Fetching bill with ID: {}", id);
        try {
            Bill bill = billingService.getBillById(id);
            return ResponseEntity.ok(bill);
        } catch (BillNotFoundException e) {
            logger.error("Bill not found for ID: {}", id);
            return ResponseEntity.status(404).body(null);
        } catch (Exception e) {
            logger.error("Failed to fetch bill ID: {}. Error: {}", id, e.getMessage(), e);
            return ResponseEntity.internalServerError().body(null);
        }
    }
}