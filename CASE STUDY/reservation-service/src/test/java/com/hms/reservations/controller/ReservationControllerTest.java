package com.hms.reservations.controller;

import com.hms.reservations.client.RoomClient;
import com.hms.reservations.entity.Reservation;
import com.hms.reservations.entity.ReservationSearchCriteria;
import com.hms.reservations.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ReservationControllerTest {

    @Mock
    private ReservationService reservationService;

    @InjectMocks
    private ReservationController reservationController;

    private Reservation reservation;
    private ReservationSearchCriteria searchCriteria;
    private RoomClient.Room room;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        reservation = new Reservation();
        reservation.setId(1L);
        reservation.setGuestId(456L);
        reservation.setRoomId(789L);
        reservation.setStatus("Confirmed");

        searchCriteria = new ReservationSearchCriteria();
        searchCriteria.setCheckIn("2025-06-01");
        searchCriteria.setCheckOut("2025-06-05");

        room = new RoomClient.Room();
        room.setId(789L);
        room.setRate(99.99);
    }

    @Test
    void getAllReservations_ReturnsReservationList() {
        List<Reservation> reservations = Arrays.asList(reservation);
        when(reservationService.getAllReservations()).thenReturn(reservations);

        ResponseEntity<List<Reservation>> response = reservationController.getAllReservations();

        assertEquals(200, response.getStatusCode().value(), "Expected 200 OK status");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals(1, response.getBody().size(), "Expected one reservation in response");
        assertEquals(1L, response.getBody().get(0).getId(), "Expected correct reservation ID");
        assertEquals(456L, response.getBody().get(0).getGuestId(), "Expected correct guest ID");
        assertEquals(789L, response.getBody().get(0).getRoomId(), "Expected correct room ID");
        assertEquals("Confirmed", response.getBody().get(0).getStatus(), "Expected correct status");
        verify(reservationService, times(1)).getAllReservations();
    }

    @Test
    void getReservationById_ReturnsReservation_WhenFound() {
        when(reservationService.getReservationById(1L)).thenReturn(reservation);

        ResponseEntity<Reservation> response = reservationController.getReservationById(1L);

        assertEquals(200, response.getStatusCode().value(), "Expected 200 OK status");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals(1L, response.getBody().getId(), "Expected correct reservation ID");
        assertEquals(456L, response.getBody().getGuestId(), "Expected correct guest ID");
        assertEquals(789L, response.getBody().getRoomId(), "Expected correct room ID");
        assertEquals("Confirmed", response.getBody().getStatus(), "Expected correct status");
        verify(reservationService, times(1)).getReservationById(1L);
    }

    @Test
    void updateReservation_ReturnsUpdatedReservation_WhenSuccessful() {
        when(reservationService.updateReservation(eq(1L), any(Reservation.class))).thenReturn(reservation);

        ResponseEntity<Reservation> response = reservationController.updateReservation(1L, reservation);

        assertEquals(200, response.getStatusCode().value(), "Expected 200 OK status");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals(1L, response.getBody().getId(), "Expected correct reservation ID");
        assertEquals(456L, response.getBody().getGuestId(), "Expected correct guest ID");
        assertEquals(789L, response.getBody().getRoomId(), "Expected correct room ID");
        assertEquals("Confirmed", response.getBody().getStatus(), "Expected correct status");
        verify(reservationService, times(1)).updateReservation(eq(1L), any(Reservation.class));
    }

    @Test
    void deleteReservation_Returns200_WhenSuccessful() {
        doNothing().when(reservationService).deleteReservation(1L);

        ResponseEntity<Void> response = reservationController.deleteReservation(1L);

        assertEquals(200, response.getStatusCode().value(), "Expected 200 OK status");
        assertNull(response.getBody(), "Response body should be null");
        verify(reservationService, times(1)).deleteReservation(1L);
    }

    @Test
    void getAvailableRooms_ReturnsRoomList_WhenSuccessful() {
        List<RoomClient.Room> rooms = Arrays.asList(room);
        when(reservationService.getAvailableRooms(any(ReservationSearchCriteria.class))).thenReturn(rooms);

        ResponseEntity<List<RoomClient.Room>> response = reservationController.getAvailableRooms(searchCriteria);

        assertEquals(200, response.getStatusCode().value(), "Expected 200 OK status");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals(1, response.getBody().size(), "Expected one available room");
        assertEquals(789L, response.getBody().get(0).getId(), "Expected correct room ID");
        assertEquals(99.99, response.getBody().get(0).getRate(), "Expected correct room rate");
        verify(reservationService, times(1)).getAvailableRooms(any(ReservationSearchCriteria.class));
    }
}
