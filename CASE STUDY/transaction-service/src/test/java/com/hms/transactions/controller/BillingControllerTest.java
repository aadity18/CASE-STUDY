//package com.hms.transactions.controller;
//
//import com.hms.transactions.dto.BillingMessage;
//import com.hms.transactions.entity.Bill;
//import com.hms.transactions.entity.Payment;
//import com.hms.transactions.service.BillingService;
//import com.hms.transactions.service.PaymentService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//import org.springframework.http.ResponseEntity;
//
//import java.time.LocalDate;
//import java.time.format.DateTimeFormatter;
//import java.util.Arrays;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.*;
//
//class BillingControllerTest {
//
//    @Mock
//    private BillingService billingService;
//
//    @Mock
//    private PaymentService paymentService;
//
//    @InjectMocks
//    private BillingController billingController;
//
//    private BillingMessage billingMessage;
//    private Bill bill;
//    private Payment payment;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this); // Initialize Mockito annotations
//        billingMessage = new BillingMessage();
//        billingMessage.setReservationId(123L);
//        billingMessage.setGuestId(456L);
//        billingMessage.setTotalAmount(1000.0);
//
//        bill = new Bill();
//        bill.setBillingNo("BILL-123");
//        bill.setQuantity(1);
//        bill.setPrice(1000.0);
//        bill.setTaxes(100.0);
//        bill.setTotalCost(1100.0);
//        bill.setDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
//        bill.setServices("Room Stay");
//        bill.setUnit("Stay");
//
//        payment = new Payment();
//        payment.setTotal(1100);
//        payment.setPayTime(LocalDate.now().toString());
//        payment.setStatus("created");
//    }
//
////    // Rest of the test methods remain unchanged
////    @Test
////    void processBilling_Returns200_WhenSuccessful() {
////        when(billingService.issueBill(any(Bill.class))).thenReturn(bill);
////        when(paymentService.addPayment(any(Payment.class))).thenReturn(payment);
////        ResponseEntity<Void> response = billingController.processBilling(billingMessage);
////        assertEquals(200, response.getStatusCodeValue(), "Expected 200 OK status");
////        assertNull(response.getBody(), "Response body should be null");
////        verify(billingService, times(1)).issueBill(any(Bill.class));
////        verify(paymentService, times(1)).addPayment(any(Payment.class));
////    }
////
////    @Test
////    void processBilling_Returns500_WhenPaymentFails() {
////        when(billingService.issueBill(any(Bill.class))).thenReturn(bill);
////        when(paymentService.addPayment(any(Payment.class)))
////                .thenThrow(new RuntimeException("Payment processing failed"));
////        ResponseEntity<Void> response = billingController.processBilling(billingMessage);
////        assertEquals(500, response.getStatusCodeValue(), "Expected 500 Internal Server Error status");
////        assertNull(response.getBody(), "Response body should be null");
////        verify(billingService, times(1)).issueBill(any(Bill.class));
////        verify(paymentService, times(1)).addPayment(any(Payment.class));
////    }
//
//    @Test
//    void getAllBills_ReturnsBillList() {
//        List<Bill> bills = Arrays.asList(bill);
//        when(billingService.getAllBills()).thenReturn(bills);
//        List<Bill> response = billingController.getAllBills();
//        assertNotNull(response, "Response should not be null");
//        assertEquals(1, response.size(), "Expected one bill in response");
//        assertEquals("BILL-123", response.get(0).getBillingNo(), "Expected correct billing number");
//        assertEquals(1100.0, response.get(0).getTotalCost(), "Expected correct total cost");
//        assertEquals("Room Stay", response.get(0).getServices(), "Expected correct services");
//        verify(billingService, times(1)).getAllBills();
//    }
//
//    @Test
//    void getBillById_ReturnsBill_WhenFound() {
//        when(billingService.getBillById(1L)).thenReturn(bill);
//        ResponseEntity<Bill> response = billingController.getBillById(1L);
//        assertEquals(200, response.getStatusCodeValue(), "Expected 200 OK status");
//        assertNotNull(response.getBody(), "Response body should not be null");
//        assertEquals("BILL-123", response.getBody().getBillingNo(), "Expected correct billing number");
//        assertEquals(1100.0, response.getBody().getTotalCost(), "Expected correct total cost");
//        assertEquals("Room Stay", response.getBody().getServices(), "Expected correct services");
//        verify(billingService, times(1)).getBillById(1L);
//    }
//
//    @Test
//    void getBillById_Returns404_WhenNotFound() {
//        when(billingService.getBillById(1L)).thenThrow(new RuntimeException("Bill with ID 1 not found"));
//        RuntimeException thrown = assertThrows(RuntimeException.class, () -> billingController.getBillById(1L),
//                "Expected RuntimeException to be thrown");
//        assertEquals("Bill with ID 1 not found", thrown.getMessage(), "Expected correct exception message");
//        verify(billingService, times(1)).getBillById(1L);
//    }
//}