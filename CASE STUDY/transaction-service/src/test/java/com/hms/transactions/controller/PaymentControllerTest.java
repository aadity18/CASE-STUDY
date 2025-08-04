package com.hms.transactions.controller;

import com.hms.transactions.entity.Payment;
import com.hms.transactions.service.PaymentService;
import com.razorpay.RazorpayException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PaymentControllerTest {

    @Mock
    private PaymentService paymentService;

    @InjectMocks
    private PaymentController paymentController;

    private Payment payment;
    private Map<String, Object> orderRequest;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this); // Initialize Mockito annotations
        payment = new Payment();
        payment.setTotal(1000);
        payment.setPayTime("2025-05-15");
        payment.setStatus("created");

        orderRequest = new HashMap<>();
        orderRequest.put("amount", 1000);
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "receipt_123");
    }

    @Test
    void addPayment_ReturnsPayment_WhenSuccessful() {
        when(paymentService.addPayment(any(Payment.class))).thenReturn(payment);
        Payment response = paymentController.addPayment(payment);
        assertNotNull(response, "Response should not be null");
        assertEquals(1000, response.getTotal(), "Expected correct total amount");
        assertEquals("created", response.getStatus(), "Expected correct payment status");
        assertEquals("2025-05-15", response.getPayTime(), "Expected correct pay time");
        verify(paymentService, times(1)).addPayment(any(Payment.class));
    }

    @Test
    void addPayment_Returns404_WhenPaymentExists() {
        when(paymentService.addPayment(any(Payment.class)))
                .thenThrow(new RuntimeException("Payment already exists"));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> paymentController.addPayment(payment),
                "Expected RuntimeException to be thrown");
        assertEquals("Payment already exists", thrown.getMessage(), "Expected correct exception message");
        verify(paymentService, times(1)).addPayment(any(Payment.class));
    }

    @Test
    void createOrder_ReturnsOrderId_WhenSuccessful() throws RazorpayException {
        when(paymentService.createOrder(1000, "INR", "receipt_123")).thenReturn("order_123");
        Map<String, String> response = paymentController.createOrder(orderRequest);
        assertNotNull(response, "Response should not be null");
        assertEquals("order_123", response.get("orderId"), "Expected correct order ID");
        verify(paymentService, times(1)).createOrder(1000, "INR", "receipt_123");
    }

    @Test
    void createOrder_ThrowsRazorpayException_WhenFails() throws RazorpayException {
        when(paymentService.createOrder(anyInt(), anyString(), anyString()))
                .thenThrow(new RazorpayException("Razorpay error"));
        RazorpayException thrown = assertThrows(RazorpayException.class,
                () -> paymentController.createOrder(orderRequest),
                "Expected RazorpayException to be thrown");
        assertEquals("Razorpay error", thrown.getMessage(), "Expected correct exception message");
        verify(paymentService, times(1)).createOrder(1000, "INR", "receipt_123");
    }

    @Test
    void getAllPayments_ReturnsPaymentList() {
        List<Payment> payments = Arrays.asList(payment);
        when(paymentService.getAllPayments()).thenReturn(payments);
        List<Payment> response = paymentController.getAllPayments();
        assertNotNull(response, "Response should not be null");
        assertEquals(1, response.size(), "Expected one payment in response");
        assertEquals(1000, response.get(0).getTotal(), "Expected correct total amount");
        assertEquals("created", response.get(0).getStatus(), "Expected correct payment status");
        assertEquals("2025-05-15", response.get(0).getPayTime(), "Expected correct pay time");
        verify(paymentService, times(1)).getAllPayments();
    }

    @Test
    void getPaymentById_ReturnsPayment_WhenFound() {
        Optional<Payment> optionalPayment = Optional.of(payment);
        when(paymentService.getPaymentById(1L)).thenReturn(optionalPayment);
        Optional<Payment> response = paymentController.getPaymentById(1L);
        assertTrue(response.isPresent(), "Expected payment to be present");
        assertEquals(1000, response.get().getTotal(), "Expected correct total amount");
        assertEquals("created", response.get().getStatus(), "Expected correct payment status");
        assertEquals("2025-05-15", response.get().getPayTime(), "Expected correct pay time");
        verify(paymentService, times(1)).getPaymentById(1L);
    }

    @Test
    void getPaymentById_ReturnsEmpty_WhenNotFound() {
        when(paymentService.getPaymentById(1L)).thenReturn(Optional.empty());
        Optional<Payment> response = paymentController.getPaymentById(1L);
        assertFalse(response.isPresent(), "Expected no payment to be present");
        verify(paymentService, times(1)).getPaymentById(1L);
    }
}