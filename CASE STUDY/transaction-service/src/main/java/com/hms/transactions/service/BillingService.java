package com.hms.transactions.service;

import com.hms.transactions.client.ReservationClient;
import com.hms.transactions.entity.Bill;
import com.hms.transactions.exception.BillNotFoundException;
import com.hms.transactions.repository.BillRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class BillingService {

    private static final Logger logger = LoggerFactory.getLogger(BillingService.class);

    private final BillRepository billRepository;
    private final ReservationClient reservationClient;
    private RazorpayClient razorpayClient;

    // Hardcoded Razorpay test credentials
    private final String razorpayKeyId = "rzp_test_UTaaVl5zHM41r4";
    private final String razorpayKeySecret = "9S3MSdhF8AA2o2qacImkt73Z";

    @Autowired
    public BillingService(BillRepository billRepository, ReservationClient reservationClient) {
        this.billRepository = billRepository;
        this.reservationClient = reservationClient;
    }

    @PostConstruct
    public void initRazorpayClient() throws RazorpayException {
        logger.info("Initializing Razorpay client with key ID: {}", razorpayKeyId);
        this.razorpayClient = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
    }

    @Transactional
    public Bill createBill(Long reservationId, BigDecimal baseAmount) {
        logger.info("Creating bill for reservation ID: {}, base amount: {}", reservationId, baseAmount);

        // Validate inputs
        if (reservationId == null || baseAmount == null || baseAmount.compareTo(BigDecimal.ZERO) <= 0) {
            logger.error("Invalid input: reservationId or baseAmount is null or non-positive");
            throw new IllegalArgumentException("Reservation ID and positive base amount are required");
        }

        BigDecimal taxRate = new BigDecimal("0.10");
        BigDecimal taxAmount = baseAmount.multiply(taxRate);

        Bill bill = new Bill();
        bill.setReservationId(reservationId);
        bill.setBaseAmount(baseAmount);
        bill.setTaxAmount(taxAmount);
       // bill.setBaseAmount(totalAmount); // Fixed: Set totalAmount instead of baseAmount
        bill.setCode(generateNextBillCode());
        bill.setStatus("UNPAID");
        bill.setPaymentDate(null);

        Bill savedBill = billRepository.save(bill);
        logger.info("Bill created successfully: ID={}, code={}", savedBill.getId(), savedBill.getCode());
        return savedBill;
    }

    public String initiatePayment(Bill bill) throws RazorpayException {
        logger.info("Initiating payment for bill ID: {}, code: {}", bill.getId(), bill.getCode());

        // Removed redundant null/zero check as per static analysis suggestion

        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", bill.getTotalAmount().multiply(new BigDecimal(100)).intValue());
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", bill.getCode());

        logger.debug("Razorpay order request: {}", orderRequest.toString());

        try {
            Order order = razorpayClient.orders.create(orderRequest);
            String razorpayOrderId = order.get("id");
            logger.info("Razorpay order created: orderId={}", razorpayOrderId);

            bill.setRazorpayOrderId(razorpayOrderId);
            billRepository.save(bill);
            logger.debug("Bill updated with razorpayOrderId: {}", razorpayOrderId);

            return razorpayOrderId;
        } catch (RazorpayException e) {
            logger.error("Failed to create Razorpay order for bill ID: {}. Error: {}", bill.getId(), e.getMessage(), e);
            throw e;
        }
    }


    @Transactional
    public void confirmPayment(String razorpayPaymentId, String razorpayOrderId) {
        logger.info("Confirming payment for order ID: {}, payment ID: {}", razorpayOrderId, razorpayPaymentId);

        Bill bill = billRepository.findByRazorpayOrderId(razorpayOrderId)
                .orElseThrow(() -> {
                    logger.error("Bill not found for order ID: {}", razorpayOrderId);
                    return new BillNotFoundException("Bill not found for order: " + razorpayOrderId);
                });

        bill.setRazorpayPaymentId(razorpayPaymentId);
        bill.setStatus("PAID");
        bill.setPaymentDate(LocalDateTime.now());
        billRepository.save(bill);
        logger.info("Payment confirmed for bill ID: {}", bill.getId());

        try {
            reservationClient.sendReservationConfirmation(bill.getReservationId());
            logger.info("Triggered reservation confirmation notification for reservation ID: {}", bill.getReservationId());
        } catch (Exception e) {
            logger.error("Failed to trigger reservation confirmation for reservation ID: {}. Error: {}", 
                    bill.getReservationId(), e.getMessage(), e);
            // Not throwing exception to avoid rolling back payment confirmation
        }
    }

    public Bill getBillById(Long id) {
        logger.info("Fetching bill by ID: {}", id);
        return billRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Bill not found for ID: {}", id);
                    return new BillNotFoundException("Bill with ID " + id + " not found");
                });
    }

    private String generateNextBillCode() {
        Optional<Bill> lastBill = billRepository.findTopByOrderByIdDesc();
        int nextNumber = lastBill.map(b -> {
            String[] parts = b.getCode().split("-");
            return Integer.parseInt(parts[parts.length - 1]) + 1;
        }).orElse(1);
        String billCode = String.format("BILL-%04d", nextNumber);
        logger.debug("Generated bill code: {}", billCode);
        return billCode;
    }
}