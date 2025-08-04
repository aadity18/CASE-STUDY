package com.hms.guests.controller;

import com.hms.guests.entity.Guest;
import com.hms.guests.service.GuestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class GuestControllerTest {

    @Mock
    private GuestService guestService;

    @InjectMocks
    private GuestController guestController;

    private Guest guest;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        guest = new Guest();
        guest.setId(1L);
        guest.setName("John Doe");
        guest.setEmail("john.doe@example.com");
    }

    @Test
    void getAllGuests_ReturnsGuestList() {
        // Arrange: Mock service to return a list of guests
        List<Guest> guests = Arrays.asList(guest);
        when(guestService.getAllGuests()).thenReturn(guests);

        // Act: Call controller method
        ResponseEntity<List<Guest>> response = guestController.getAllGuests();

        // Assert: Verify 200 OK and response body
        assertEquals(HttpStatus.OK, response.getStatusCode(), "Expected 200 OK status");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals(1, response.getBody().size(), "Expected one guest in response");
        assertEquals(1L, response.getBody().get(0).getId(), "Expected correct guest ID");
        assertEquals("John Doe", response.getBody().get(0).getName(), "Expected correct name");
        assertEquals("john.doe@example.com", response.getBody().get(0).getEmail(), "Expected correct email");
        verify(guestService, times(1)).getAllGuests();
    }

    @Test
    void getGuestById_ReturnsGuest_WhenFound() {
        // Arrange: Mock service to return a guest
        when(guestService.getGuestById(1L)).thenReturn(guest);

        // Act: Call controller method
        ResponseEntity<Guest> response = guestController.getGuestById(1L);

        // Assert: Verify 200 OK and response body
        assertEquals(HttpStatus.OK, response.getStatusCode(), "Expected 200 OK status");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals(1L, response.getBody().getId(), "Expected correct guest ID");
        assertEquals("John Doe", response.getBody().getName(), "Expected correct name");
        assertEquals("john.doe@example.com", response.getBody().getEmail(), "Expected correct email");
        verify(guestService, times(1)).getGuestById(1L);
    }

    @Test
    void getGuestById_Returns404_WhenNotFound() {
        // Arrange: Mock service to throw exception
        when(guestService.getGuestById(1L)).thenThrow(new RuntimeException("Guest with ID 1 not found"));

        // Act & Assert: Verify exception is thrown and handled
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> guestController.getGuestById(1L),
                "Expected RuntimeException to be thrown");
        assertEquals("Guest with ID 1 not found", thrown.getMessage(), "Expected correct exception message");

        // Verify: Exception handler returns 404
        ResponseEntity<String> response = guestController.handleRuntimeException(
                new RuntimeException("Guest with ID 1 not found"));
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode(), "Expected 404 status from exception handler");
        assertEquals("Guest with ID 1 not found", response.getBody(), "Expected correct error message");
        verify(guestService, times(1)).getGuestById(1L);
    }

    @Test
    void addGuest_ReturnsGuest_WhenSuccessful() {
        // Arrange: Mock service to return saved guest
        when(guestService.addGuest(any(Guest.class))).thenReturn(guest);

        // Act: Call controller method
        ResponseEntity<Guest> response = guestController.addGuest(guest);

        // Assert: Verify 200 OK and response body
        assertEquals(HttpStatus.OK, response.getStatusCode(), "Expected 200 OK status");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals(1L, response.getBody().getId(), "Expected correct guest ID");
        assertEquals("John Doe", response.getBody().getName(), "Expected correct name");
        assertEquals("john.doe@example.com", response.getBody().getEmail(), "Expected correct email");
        verify(guestService, times(1)).addGuest(any(Guest.class));
    }

    @Test
    void addGuest_Returns404_WhenGuestExists() {
        // Arrange: Mock service to throw exception
        when(guestService.addGuest(any(Guest.class)))
                .thenThrow(new RuntimeException("Guest with ID 1 already exists"));

        // Act & Assert: Verify exception is thrown and handled
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> guestController.addGuest(guest),
                "Expected RuntimeException to be thrown");
        assertEquals("Guest with ID 1 already exists", thrown.getMessage(), "Expected correct exception message");

        // Verify: Exception handler returns 404
        ResponseEntity<String> response = guestController.handleRuntimeException(
                new RuntimeException("Guest with ID 1 already exists"));
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode(), "Expected 404 status from exception handler");
        assertEquals("Guest with ID 1 already exists", response.getBody(), "Expected correct error message");
        verify(guestService, times(1)).addGuest(any(Guest.class));
    }

    @Test
    void updateGuest_ReturnsUpdatedGuest_WhenSuccessful() {
        // Arrange: Mock service to return updated guest
        when(guestService.updateGuest(eq(1L), any(Guest.class))).thenReturn(guest);

        // Act: Call controller method
        ResponseEntity<Guest> response = guestController.updateGuest(1L, guest);

        // Assert: Verify 200 OK and response body
        assertEquals(HttpStatus.OK, response.getStatusCode(), "Expected 200 OK status");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals(1L, response.getBody().getId(), "Expected correct guest ID");
        assertEquals("John Doe", response.getBody().getName(), "Expected correct name");
        assertEquals("john.doe@example.com", response.getBody().getEmail(), "Expected correct email");
        verify(guestService, times(1)).updateGuest(eq(1L), any(Guest.class));
    }

    @Test
    void updateGuest_Returns404_WhenNotFound() {
        // Arrange: Mock service to throw exception
        when(guestService.updateGuest(eq(1L), any(Guest.class)))
                .thenThrow(new RuntimeException("Guest with ID 1 not found"));

        // Act & Assert: Verify exception is thrown and handled
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> guestController.updateGuest(1L, guest),
                "Expected RuntimeException to be thrown");
        assertEquals("Guest with ID 1 not found", thrown.getMessage(), "Expected correct exception message");

        // Verify: Exception handler returns 404
        ResponseEntity<String> response = guestController.handleRuntimeException(
                new RuntimeException("Guest with ID 1 not found"));
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode(), "Expected 404 status from exception handler");
        assertEquals("Guest with ID 1 not found", response.getBody(), "Expected correct error message");
        verify(guestService, times(1)).updateGuest(eq(1L), any(Guest.class));
    }

    @Test
    void deleteGuest_Returns200_WhenSuccessful() {
        // Arrange: Mock service void method
        doNothing().when(guestService).deleteGuest(1L);

        // Act: Call controller method
        ResponseEntity<Void> response = guestController.deleteGuest(1L);

        // Assert: Verify 200 OK and no body
        assertEquals(HttpStatus.OK, response.getStatusCode(), "Expected 200 OK status");
        assertNull(response.getBody(), "Response body should be null");
        verify(guestService, times(1)).deleteGuest(1L);
    }

    @Test
    void deleteGuest_Returns404_WhenNotFound() {
        // Arrange: Mock service to throw exception
        doThrow(new RuntimeException("Guest with ID 1 not found")).when(guestService).deleteGuest(1L);

        // Act & Assert: Verify exception is thrown and handled
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> guestController.deleteGuest(1L),
                "Expected RuntimeException to be thrown");
        assertEquals("Guest with ID 1 not found", thrown.getMessage(), "Expected correct exception message");

        // Verify: Exception handler returns 404
        ResponseEntity<String> response = guestController.handleRuntimeException(
                new RuntimeException("Guest with ID 1 not found"));
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode(), "Expected 404 status from exception handler");
        assertEquals("Guest with ID 1 not found", response.getBody(), "Expected correct error message");
        verify(guestService, times(1)).deleteGuest(1L);
    }
}
