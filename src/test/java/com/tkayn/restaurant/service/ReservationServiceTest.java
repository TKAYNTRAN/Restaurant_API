package com.tkayn.restaurant.service;

import com.tkayn.restaurant.dto.reservation.ReservationRequest;
import com.tkayn.restaurant.dto.reservation.ReservationResponse;
import com.tkayn.restaurant.entity.Reservation;
import com.tkayn.restaurant.entity.RestaurantTable;
import com.tkayn.restaurant.entity.User;
import com.tkayn.restaurant.enums.ReservationStatus;
import com.tkayn.restaurant.exception.BusinessException;
import com.tkayn.restaurant.exception.ResourceNotFoundException;
import com.tkayn.restaurant.repository.ReservationRepository;
import com.tkayn.restaurant.repository.RestaurantTableRepository;
import com.tkayn.restaurant.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private RestaurantTableRepository tableRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ReservationService reservationService;

    private RestaurantTable table;
    private ReservationRequest request;
    private User customer;

    @BeforeEach
    void setUp() {
        table = RestaurantTable.builder()
                .id(1L)
                .tableNumber("A01")
                .capacity(4)
                .build();

        customer = User.builder()
                .id(1L)
                .username("customer1")
                .fullName("Test Customer")
                .build();

        request = new ReservationRequest();
        request.setTableId(1L);
        request.setReservationTime(LocalDateTime.now().plusDays(1));
        request.setEndTime(LocalDateTime.now().plusDays(1).plusHours(2));
        request.setNumberOfGuests(2);
        request.setSpecialRequests("Near window");
    }

    @Test
    void createReservation_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(tableRepository.countConflictingReservations(any(), any(), any())).thenReturn(0L);
        when(reservationRepository.save(any())).thenAnswer(inv -> {
            Reservation r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        ReservationResponse response = reservationService.createReservation(request, 1L);

        assertNotNull(response);
        assertEquals(1L, response.getTableId());
        assertEquals(2, response.getNumberOfGuests());
        assertEquals(ReservationStatus.PENDING, response.getStatus());
        assertNotNull(response.getConfirmationCode());
        assertEquals("Test Customer", response.getCustomerName());
    }

    @Test
    void createReservation_TableNotFound() {
        when(tableRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                reservationService.createReservation(request, 1L));
    }

    @Test
    void createReservation_CapacityExceeded() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        request.setNumberOfGuests(6); // Table capacity is 4

        BusinessException exception = assertThrows(BusinessException.class, () ->
                reservationService.createReservation(request, 1L));

        assertEquals("TABLE_CAPACITY_EXCEEDED", exception.getErrorCode());
    }

    @Test
    void createReservation_TimeConflict() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(tableRepository.countConflictingReservations(any(), any(), any())).thenReturn(1L);

        BusinessException exception = assertThrows(BusinessException.class, () ->
                reservationService.createReservation(request, 1L));

        assertEquals("RESERVATION_TIME_CONFLICT", exception.getErrorCode());
    }

    @Test
    void isTableAvailable_NoConflict() {
        when(tableRepository.countConflictingReservations(any(), any(), any())).thenReturn(0L);

        boolean available = reservationService.isTableAvailable(1L,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(2));

        assertTrue(available);
    }

    @Test
    void isTableAvailable_HasConflict() {
        when(tableRepository.countConflictingReservations(any(), any(), any())).thenReturn(1L);

        boolean available = reservationService.isTableAvailable(1L,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(2));

        assertFalse(available);
    }
}
