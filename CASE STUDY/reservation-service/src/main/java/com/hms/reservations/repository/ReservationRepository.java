package com.hms.reservations.repository;

import com.hms.reservations.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    Optional<Reservation> findByCode(String code);
    Optional<Reservation> findTopByOrderByIdDesc(); // New method for getting last reservation
}