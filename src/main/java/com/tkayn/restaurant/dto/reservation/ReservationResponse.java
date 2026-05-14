package com.tkayn.restaurant.dto.reservation;

import com.tkayn.restaurant.enums.ReservationStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReservationResponse {
    private Long id;
    private Long customerId;
    private String customerName;
    private Long tableId;
    private String tableNumber;
    private LocalDateTime reservationTime;
    private LocalDateTime endTime;
    private Integer numberOfGuests;
    private String specialRequests;
    private ReservationStatus status;
    private String confirmationCode;
    private LocalDateTime createdAt;
    private Boolean hasPreorder;
    private Boolean hasReview;
}
