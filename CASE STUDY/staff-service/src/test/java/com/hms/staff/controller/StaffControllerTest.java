package com.hms.staff.controller;

import com.hms.staff.entity.Staff;
import com.hms.staff.service.StaffService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class StaffControllerTest {

    @Mock
    private StaffService staffService;

    @InjectMocks
    private StaffController staffController;

    private Staff staff;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        staff = new Staff();
        staff.setId(1L);
        staff.setCode("EMP001");
        staff.setName("Jane Doe");
    }

    @Test
    void getAllStaff_Success() {
        List<Staff> staffList = Arrays.asList(staff);
        when(staffService.getAllStaff()).thenReturn(staffList);

        ResponseEntity<List<Staff>> response = staffController.getAllStaff();

        assertEquals(200, response.getStatusCode().value(), "Expected 200 OK status");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals(1, response.getBody().size(), "Expected one staff in response");
        assertEquals("EMP001", response.getBody().get(0).getCode(), "Expected correct staff code");
        verify(staffService, times(1)).getAllStaff();
    }

    @Test
    void getStaffById_Success() {
        when(staffService.getStaffById(1L)).thenReturn(staff);

        ResponseEntity<Staff> response = staffController.getStaffById(1L);

        assertEquals(200, response.getStatusCode().value(), "Expected 200 OK status");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals("Jane Doe", response.getBody().getName(), "Expected correct staff name");
        verify(staffService, times(1)).getStaffById(1L);
    }

    @Test
    void getStaffById_ThrowsException_WhenNotFound() {
        when(staffService.getStaffById(1L)).thenThrow(new RuntimeException("Staff with ID 1 not found"));

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> staffController.getStaffById(1L),
                "Expected RuntimeException to be thrown");
        assertEquals("Staff with ID 1 not found", thrown.getMessage(), "Expected correct exception message");

        ResponseEntity<String> response = staffController.handleRuntimeException(
                new RuntimeException("Staff with ID 1 not found"));
        assertEquals(404, response.getStatusCode().value(), "Expected 404 status from exception handler");
        assertEquals("Staff with ID 1 not found", response.getBody(), "Expected correct error message");
        verify(staffService, times(1)).getStaffById(1L);
    }

    @Test
    void getStaffByCode_Success() {
        when(staffService.getStaffByCode("EMP001")).thenReturn(staff);

        ResponseEntity<Staff> response = staffController.getStaffByCode("EMP001");

        assertEquals(200, response.getStatusCode().value(), "Expected 200 OK status");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals("EMP001", response.getBody().getCode(), "Expected correct staff code");
        verify(staffService, times(1)).getStaffByCode("EMP001");
    }

    @Test
    void getStaffByCode_ThrowsException_WhenNotFound() {
        when(staffService.getStaffByCode("EMP001")).thenThrow(new RuntimeException("Staff with code EMP001 not found"));

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> staffController.getStaffByCode("EMP001"),
                "Expected RuntimeException to be thrown");
        assertEquals("Staff with code EMP001 not found", thrown.getMessage(), "Expected correct exception message");

        ResponseEntity<String> response = staffController.handleRuntimeException(
                new RuntimeException("Staff with code EMP001 not found"));
        assertEquals(404, response.getStatusCode().value(), "Expected 404 status from exception handler");
        assertEquals("Staff with code EMP001 not found", response.getBody(), "Expected correct error message");
        verify(staffService, times(1)).getStaffByCode("EMP001");
    }

    @Test
    void addStaff_Success() {
        when(staffService.addStaff(any(Staff.class))).thenReturn(staff);

        ResponseEntity<Staff> response = staffController.addStaff(staff);

        assertEquals(200, response.getStatusCode().value(), "Expected 200 OK status");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals("Jane Doe", response.getBody().getName(), "Expected correct staff name");
        verify(staffService, times(1)).addStaff(any(Staff.class));
    }

    @Test
    void addStaff_ThrowsException_WhenStaffExists() {
        when(staffService.addStaff(any(Staff.class)))
                .thenThrow(new RuntimeException("Staff with ID 1 already exists"));

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> staffController.addStaff(staff),
                "Expected RuntimeException to be thrown");
        assertEquals("Staff with ID 1 already exists", thrown.getMessage(), "Expected correct exception message");

        ResponseEntity<String> response = staffController.handleRuntimeException(
                new RuntimeException("Staff with ID 1 already exists"));
        assertEquals(404, response.getStatusCode().value(), "Expected 404 status from exception handler");
        assertEquals("Staff with ID 1 already exists", response.getBody(), "Expected correct error message");
        verify(staffService, times(1)).addStaff(any(Staff.class));
    }

    @Test
    void updateStaff_Success() {
        Staff updatedStaff = new Staff();
        updatedStaff.setId(1L);
        updatedStaff.setCode("EMP002");
        updatedStaff.setName("John Smith");
        when(staffService.updateStaff(eq(1L), any(Staff.class))).thenReturn(updatedStaff);

        ResponseEntity<Staff> response = staffController.updateStaff(1L, updatedStaff);

        assertEquals(200, response.getStatusCode().value(), "Expected 200 OK status");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals("EMP002", response.getBody().getCode(), "Expected correct staff code");
        verify(staffService, times(1)).updateStaff(eq(1L), any(Staff.class));
    }

    @Test
    void updateStaff_ThrowsException_WhenNotFound() {
        when(staffService.updateStaff(eq(1L), any(Staff.class)))
                .thenThrow(new RuntimeException("Staff with ID 1 not found"));

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> staffController.updateStaff(1L, staff),
                "Expected RuntimeException to be thrown");
        assertEquals("Staff with ID 1 not found", thrown.getMessage(), "Expected correct exception message");

        ResponseEntity<String> response = staffController.handleRuntimeException(
                new RuntimeException("Staff with ID 1 not found"));
        assertEquals(404, response.getStatusCode().value(), "Expected 404 status from exception handler");
        assertEquals("Staff with ID 1 not found", response.getBody(), "Expected correct error message");
        verify(staffService, times(1)).updateStaff(eq(1L), any(Staff.class));
    }

    @Test
    void deleteStaff_Success() {
        doNothing().when(staffService).deleteStaff(1L);

        ResponseEntity<Void> response = staffController.deleteStaff(1L);

        assertEquals(200, response.getStatusCode().value(), "Expected 200 OK status");
        assertNull(response.getBody(), "Response body should be null");
        verify(staffService, times(1)).deleteStaff(1L);
    }

    @Test
    void deleteStaff_ThrowsException_WhenNotFound() {
        doThrow(new RuntimeException("Staff with ID 1 not found")).when(staffService).deleteStaff(1L);

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> staffController.deleteStaff(1L),
                "Expected RuntimeException to be thrown");
        assertEquals("Staff with ID 1 not found", thrown.getMessage(), "Expected correct exception message");

        ResponseEntity<String> response = staffController.handleRuntimeException(
                new RuntimeException("Staff with ID 1 not found"));
        assertEquals(404, response.getStatusCode().value(), "Expected 404 status from exception handler");
        assertEquals("Staff with ID 1 not found", response.getBody(), "Expected correct error message");
        verify(staffService, times(1)).deleteStaff(1L);
    }
}
