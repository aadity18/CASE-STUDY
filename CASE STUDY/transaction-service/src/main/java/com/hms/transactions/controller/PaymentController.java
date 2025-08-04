package com.hms.transactions.controller;

import com.hms.transactions.entity.Payment;
import com.hms.transactions.service.PaymentService;
import com.razorpay.RazorpayException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/add-payment")
    public Payment addPayment(@RequestBody Payment payment) {
        return paymentService.addPayment(payment);
    }

    @PostMapping("/create-order")
    public Map<String, String> createOrder(@RequestBody Map<String, Object> request) throws RazorpayException {
        int amount = (int) request.get("amount");
        String currency = (String) request.get("currency");
        String receipt = (String) request.get("receipt");
        String orderId = paymentService.createOrder(amount, currency, receipt);
        Map<String, String> response = new HashMap<>();
        response.put("orderId", orderId);
        return response;
    }

    @GetMapping
    public List<Payment> getAllPayments() {
        return paymentService.getAllPayments();
    }

    @GetMapping("/{id}")
    public Optional<Payment> getPaymentById(@PathVariable Long id) {
        return paymentService.getPaymentById(id);
    }
}
