package com.hms.reservations.controller;

import com.hms.reservations.client.RoomClient;
import com.hms.reservations.entity.Reservation;
import com.hms.reservations.entity.ReservationSearchCriteria;
import com.hms.reservations.service.ReservationService;
import com.hms.reservations.service.ReservationService.ReservationNotFoundException;
import com.hms.reservations.service.ReservationService.ReservationConflictException;
import com.hms.reservations.service.ReservationService.ReservationServiceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/last-id")
    public ResponseEntity<Long> getLastReservationId() {
        return ResponseEntity.ok(reservationService.getLastReservationId());
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> addReservation(@RequestBody Reservation reservation) {
        Map<String, Object> response = reservationService.addReservation(reservation);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<Reservation>> getAllReservations() {
        List<Reservation> reservations = reservationService.getAllReservations();
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Reservation> getReservationById(@PathVariable Long id) {
        Reservation reservation = reservationService.getReservationById(id);
        return ResponseEntity.ok(reservation);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Reservation> updateReservation(@PathVariable Long id, @RequestBody Reservation reservation) {
        Reservation updatedReservation = reservationService.updateReservation(id, reservation);
        return ResponseEntity.ok(updatedReservation);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Reservation> updateReservationStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        Reservation existingReservation = reservationService.getReservationById(id);
        existingReservation.setStatus(status);
        Reservation updatedReservation = reservationService.updateReservation(id, existingReservation);
        return ResponseEntity.ok(updatedReservation);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReservation(@PathVariable Long id) {
        reservationService.deleteReservation(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/available")
    public ResponseEntity<List<RoomClient.Room>> getAvailableRooms(@RequestBody ReservationSearchCriteria criteria) {
        List<RoomClient.Room> availableRooms = reservationService.getAvailableRooms(criteria);
        return ResponseEntity.ok(availableRooms);
    }

    @PostMapping("/{id}/notify")
    public ResponseEntity<String> sendReservationConfirmation(@PathVariable Long id) {
        reservationService.sendReservationConfirmation(id);
        return ResponseEntity.ok("Reservation confirmation email sent successfully");
    }

    @ExceptionHandler(ReservationNotFoundException.class)
    public ResponseEntity<String> handleReservationNotFoundException(ReservationNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(ReservationConflictException.class)
    public ResponseEntity<String> handleReservationConflictException(ReservationConflictException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(ReservationServiceException.class)
    public ResponseEntity<String> handleReservationServiceException(ReservationServiceException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
    }
}