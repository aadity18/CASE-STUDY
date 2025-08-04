package com.hms.transactions.service;

import com.hms.transactions.entity.Payment;
import com.hms.transactions.exception.PaymentException;
import com.hms.transactions.repository.PaymentRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import jakarta.annotation.PostConstruct;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    @Value("${rzp_key_id}")
    private String keyId;

    @Value("${rzp_key_secret}")
    private String keySecret;

    private RazorpayClient razorpayClient;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @PostConstruct
    public void init() throws RazorpayException {
        this.razorpayClient = new RazorpayClient(keyId, keySecret);
    }

    public String createOrder(int amount, String currency, String receipt) throws RazorpayException {
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amount * 100); // Convert to paise
        orderRequest.put("currency", currency);
        orderRequest.put("receipt", receipt);
        Order order = razorpayClient.orders.create(orderRequest);
        return order.get("id");
    }

    public Payment addPayment(Payment payment) {
        if (payment.getTotal() <= 0 || payment.getPayTime() == null || payment.getPayTime().trim().isEmpty()) {
            throw new PaymentException("Invalid payment details");
        }
        try {
            String orderId = createOrder(payment.getTotal(), "INR", "receipt_" + System.currentTimeMillis());
            payment.setStatus("created"); // Initial status
            payment.setCreditCardDetails(orderId); // Temporarily store order ID in creditCardDetails
            return paymentRepository.save(payment);
        } catch (RazorpayException e) {
            throw new PaymentException("Failed to create Razorpay order", e);
        }
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Optional<Payment> getPaymentById(Long id) {
        return paymentRepository.findById(id);
    }
}
