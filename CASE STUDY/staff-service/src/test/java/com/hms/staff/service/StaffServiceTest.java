package com.hms.staff.service;

import com.hms.staff.entity.Staff;
import com.hms.staff.repository.StaffRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class StaffServiceTest {

//    @Mock
//    private StaffRepository staffRepository;
//
//    @InjectMocks
//    private StaffService staffService;
//
//    private Staff staff;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//        staff = new Staff();
//        staff.setId(1L);
//        staff.setCode("EMP001");
//        staff.setName("Jane Doe");
//    }
//
//    @Test
//    void addStaff_Success() {
//        when(staffRepository.findById(1L)).thenReturn(Optional.empty());
//        when(staffRepository.save(any(Staff.class))).thenReturn(staff);
//
//        Staff created = staffService.addStaff(staff);
//
//        assertNotNull(created);
//        assertEquals(1L, created.getId());
//        assertEquals("EMP001", created.getCode());
//        assertEquals("Jane Doe", created.getName());
//        verify(staffRepository).findById(1L);
//        verify(staffRepository).save(staff);
//    }
//
//    @Test
//    void addStaff_ThrowsException_WhenIdExists() {
//        when(staffRepository.findById(1L)).thenReturn(Optional.of(staff));
//
//        RuntimeException ex = assertThrows(RuntimeException.class, () -> staffService.addStaff(staff));
//        assertEquals("Staff with ID 1 already exists", ex.getMessage());
//        verify(staffRepository).findById(1L);
//        verify(staffRepository, never()).save(any(Staff.class));
//    }
//
//    @Test
//    void getAllStaff_Success() {
//        List<Staff> staffList = Arrays.asList(staff);
//        when(staffRepository.findAll()).thenReturn(staffList);
//
//        List<Staff> result = staffService.getAllStaff();
//
//        assertEquals(1, result.size());
//        assertEquals("EMP001", result.get(0).getCode());
//        verify(staffRepository).findAll();
//    }
//
//    @Test
//    void getStaffById_Success() {
//        when(staffRepository.findById(1L)).thenReturn(Optional.of(staff));
//
//        Staff found = staffService.getStaffById(1L);
//
//        assertNotNull(found);
//        assertEquals(1L, found.getId());
//        assertEquals("Jane Doe", found.getName());
//        verify(staffRepository).findById(1L);
//    }
//
//    @Test
//    void getStaffById_ThrowsException_WhenNotFound() {
//        when(staffRepository.findById(1L)).thenReturn(Optional.empty());
//
//        RuntimeException ex = assertThrows(RuntimeException.class, () -> staffService.getStaffById(1L));
//        assertEquals("Staff with ID 1 not found", ex.getMessage());
//        verify(staffRepository).findById(1L);
//    }
//
//    @Test
//    void getStaffByCode_Success() {
//        when(staffRepository.findByCode("EMP001")).thenReturn(Optional.of(staff));
//
//        Staff found = staffService.getStaffByCode("EMP001");
//
//        assertNotNull(found);
//        assertEquals("EMP001", found.getCode());
//        assertEquals("Jane Doe", found.getName());
//        verify(staffRepository).findByCode("EMP001");
//    }
//
//    @Test
//    void getStaffByCode_ThrowsException_WhenNotFound() {
//        when(staffRepository.findByCode("EMP001")).thenReturn(Optional.empty());
//
//        RuntimeException ex = assertThrows(RuntimeException.class, () -> staffService.getStaffByCode("EMP001"));
//        assertEquals("Staff with code EMP001 not found", ex.getMessage());
//        verify(staffRepository).findByCode("EMP001");
//    }
//
//    @Test
//    void updateStaff_Success() {
//        Staff updatedStaff = new Staff();
//        updatedStaff.setId(1L);
//        updatedStaff.setCode("EMP002");
//        updatedStaff.setName("John Smith");
//
//        when(staffRepository.findById(1L)).thenReturn(Optional.of(staff));
//        when(staffRepository.save(any(Staff.class))).thenReturn(updatedStaff);
//
//        Staff result = staffService.updateStaff(1L, updatedStaff);
//
//        assertNotNull(result);
//        assertEquals("EMP002", result.getCode());
//        assertEquals("John Smith", result.getName());
//        verify(staffRepository).findById(1L);
//        verify(staffRepository).save(any(Staff.class));
//    }
//
//    @Test
//    void updateStaff_ThrowsException_WhenNotFound() {
//        when(staffRepository.findById(1L)).thenReturn(Optional.empty());
//
//        RuntimeException ex = assertThrows(RuntimeException.class, () -> staffService.updateStaff(1L, staff));
//        assertEquals("Staff with ID 1 not found", ex.getMessage());
//        verify(staffRepository).findById(1L);
//        verify(staffRepository, never()).save(any(Staff.class));
//    }
//
//    @Test
//    void deleteStaff_Success() {
//        when(staffRepository.findById(1L)).thenReturn(Optional.of(staff));
//        doNothing().when(staffRepository).deleteById(1L);
//
//        staffService.deleteStaff(1L);
//
//        verify(staffRepository).findById(1L);
//        verify(staffRepository).deleteById(1L);
//    }
//
//    @Test
//    void deleteStaff_ThrowsException_WhenNotFound() {
//        when(staffRepository.findById(1L)).thenReturn(Optional.empty());
//
//        RuntimeException ex = assertThrows(RuntimeException.class, () -> staffService.deleteStaff(1L));
//        assertEquals("Staff with ID 1 not found", ex.getMessage());
//        verify(staffRepository).findById(1L);
//        verify(staffRepository, never()).deleteById(any(Long.class));
//    }
}