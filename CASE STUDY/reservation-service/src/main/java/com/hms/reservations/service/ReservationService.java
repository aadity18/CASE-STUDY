package com.hms.reservations.service;

import com.hms.reservations.client.GuestClient;
import com.hms.reservations.client.RoomClient;
import com.hms.reservations.entity.Reservation;
import com.hms.reservations.entity.ReservationSearchCriteria;
import com.hms.reservations.repository.ReservationRepository;
import com.hms.reservations.dto.NotificationMessage;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RoomClient roomClient;
    private final GuestClient guestClient;
    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public ReservationService(ReservationRepository reservationRepository,
                              RoomClient roomClient,
                              GuestClient guestClient,
                              RabbitTemplate rabbitTemplate) {
        this.reservationRepository = reservationRepository;
        this.roomClient = roomClient;
        this.guestClient = guestClient;
        this.rabbitTemplate = rabbitTemplate;
    }

    public Long getLastReservationId() {
        return reservationRepository.findTopByOrderByIdDesc()
                .map(Reservation::getId)
                .orElse(0L);
    }

    public Map<String, Object> addReservation(Reservation reservation) {
        if (reservation.getCode() == null || reservation.getCode().isEmpty()) {
            Long nextId = getLastReservationId() + 1;
            reservation.setCode("RES" + String.format("%03d", nextId));
        }
        if (reservation.getRoomId() == null || reservation.getCheckInDate() == null || reservation.getCheckOutDate() == null) {
            throw new ReservationServiceException("Room ID and dates are required");
        }

        validateRoomExists(reservation.getRoomId());

        List<Reservation> existingReservations = reservationRepository.findAll();
        for (Reservation existing : existingReservations) {
            if (existing.getRoomId().equals(reservation.getRoomId()) &&
                    isOverlapping(reservation.getCheckInDate(), reservation.getCheckOutDate(),
                            existing.getCheckInDate(), existing.getCheckOutDate())) {
                throw new ReservationConflictException("Room " + reservation.getRoomId() + " is already reserved for the selected dates");
            }
        }

        reservation.setStatus("Pending");
        Reservation savedReservation = reservationRepository.save(reservation);

        Map<String, Object> response = new HashMap<>();
        response.put("reservation", savedReservation);
        return response;
    }

    public List<Reservation> getAllReservations() {
        return new ArrayList<>(reservationRepository.findAll());
    }

    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException("Reservation with ID " + id + " not found"));
    }

    public Reservation updateReservation(Long id, Reservation reservation) {
        if (!reservationRepository.existsById(id)) {
            throw new ReservationNotFoundException("Reservation with ID " + id + " not found");
        }
        if (reservation.getRoomId() == null || reservation.getCheckInDate() == null || reservation.getCheckOutDate() == null) {
            throw new ReservationServiceException("Room ID and dates are required");
        }

        validateRoomExists(reservation.getRoomId());

        reservation.setId(id);
        return reservationRepository.save(reservation);
    }

    public void deleteReservation(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ReservationNotFoundException("Reservation with ID " + id + " not found");
        }
        reservationRepository.deleteById(id);
    }

    @CircuitBreaker(name = "roomServiceCircuitBreaker", fallbackMethod = "getAvailableRoomsFallback")
    public List<RoomClient.Room> getAvailableRooms(ReservationSearchCriteria criteria) {
        if (criteria.getCheckIn() == null || criteria.getCheckOut() == null) {
            throw new ReservationServiceException("Check-in and check-out dates are required");
        }

        List<Reservation> allReservations = reservationRepository.findAll();
        List<RoomClient.Room> availableRooms = new ArrayList<>();

        RoomClient.Room[] rooms = roomClient.getAllRooms();
        if (rooms == null) {
            throw new ReservationServiceException("Failed to fetch rooms from Room Service");
        }

        for (RoomClient.Room room : rooms) {
            boolean isAvailable = true;
            for (Reservation res : allReservations) {
                if (res.getRoomId().equals(room.getId()) &&
                        isOverlapping(criteria.getCheckIn(), criteria.getCheckOut(),
                                res.getCheckInDate(), res.getCheckOutDate())) {
                    isAvailable = false;
                    break;
                }
            }
            if (isAvailable && (room.getNumberOfChildren() >= criteria.getNumberOfChildren()) &&
                    (room.getNumberOfAdults() >= criteria.getNumberOfAdults())) {
                availableRooms.add(room);
            }
        }
        return availableRooms;
    }

    public void sendReservationConfirmation(Long reservationId) {
        Reservation reservation = getReservationById(reservationId);
        GuestClient.Guest guest = guestClient.getGuestById(reservation.getGuestId());
        if (guest == null || guest.getEmail() == null) {
            throw new ReservationServiceException("Guest email not found for reservation ID " + reservationId);
        }

        RoomClient.Room room = roomClient.getRoomById(reservation.getRoomId());
        if (room == null) {
            throw new ReservationServiceException("Room not found for reservation ID " + reservationId);
        }

        String subject = "Reservation Confirmation";
        String body = String.format("""
                Dear %s,

                Your reservation is confirmed!

                Reservation Details:
                Room Number: %s
                Check-in Date: %s
                Check-out Date: %s

                Thank you for choosing our hotel. We look forward to your stay!
                """,
                guest.getName(),
                room.getCode(), reservation.getCheckInDate(), reservation.getCheckOutDate()
        );


        NotificationMessage message = new NotificationMessage(
                guest.getEmail(), subject, body, "EMAIL"
        );

        rabbitTemplate.convertAndSend("notification_queue", message);
    }

    @SuppressWarnings("unused")
    private List<RoomClient.Room> getAvailableRoomsFallback(ReservationSearchCriteria criteria, Throwable t) {
        throw new ReservationServiceException("Room Service not available, try again later");
    }

    private void validateRoomExists(Long roomId) {
        RoomClient.Room room = roomClient.getRoomById(roomId);
        if (room == null) {
            throw new ReservationServiceException("Room with ID " + roomId + " does not exist");
        }
    }

    private boolean isOverlapping(String checkIn1, String checkOut1, String checkIn2, String checkOut2) {
        return checkIn1.compareTo(checkOut2) < 0 && checkOut1.compareTo(checkIn2) > 0;
    }

    public static class ReservationNotFoundException extends RuntimeException {
        public ReservationNotFoundException(String message) {
            super(message);
        }
    }

    public static class ReservationConflictException extends RuntimeException {
        public ReservationConflictException(String message) {
            super(message);
        }
    }

    public static class ReservationServiceException extends RuntimeException {
        public ReservationServiceException(String message) {
            super(message);
        }
    }
}
