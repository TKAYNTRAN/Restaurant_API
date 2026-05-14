package com.tkayn.restaurant.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tkayn.restaurant.dto.reservation.ReservationRequest;
import com.tkayn.restaurant.dto.reservation.ReservationResponse;
import com.tkayn.restaurant.enums.ReservationStatus;
import com.tkayn.restaurant.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReservationService reservationService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(username = "1")
    void getMyReservations_Success() throws Exception {
        ReservationResponse response = new ReservationResponse();
        response.setId(1L);
        response.setTableId(1L);
        response.setStatus(ReservationStatus.PENDING);

        List<ReservationResponse> responses = Arrays.asList(response);
        when(reservationService.getCustomerReservations(1L)).thenReturn(responses);

        mockMvc.perform(get("/api/reservations/my-reservations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].id").value(1));
    }

    @Test
    @WithMockUser(username = "1")
    void createReservation_Success() throws Exception {
        ReservationRequest request = new ReservationRequest();
        request.setTableId(1L);
        request.setReservationTime(LocalDateTime.now().plusDays(1));
        request.setEndTime(LocalDateTime.now().plusDays(1).plusHours(2));
        request.setNumberOfGuests(2);

        ReservationResponse response = new ReservationResponse();
        response.setId(1L);
        response.setTableId(1L);
        response.setStatus(ReservationStatus.PENDING);
        response.setConfirmationCode("ABC123");

        when(reservationService.createReservation(any(), any())).thenReturn(response);

        mockMvc.perform(post("/api/reservations")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.confirmationCode").value("ABC123"));
    }
}
