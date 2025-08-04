package com.hms.transactions.repository;

import com.hms.transactions.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {

    // Exact query for Razorpay order ID lookup
    @Query("SELECT b FROM Bill b WHERE b.razorpayOrderId = :orderId")
    Optional<Bill> findByRazorpayOrderId(String orderId);

    // Standard ID lookup with explicit exception handling
    Optional<Bill> findById(Long id);

    // For bill code generation
    @Query("SELECT b FROM Bill b ORDER BY b.id DESC LIMIT 1")
    Optional<Bill> findTopByOrderByIdDesc();
}