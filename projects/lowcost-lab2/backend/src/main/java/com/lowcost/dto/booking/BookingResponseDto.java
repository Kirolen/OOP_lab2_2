package com.lowcost.dto.booking;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class BookingResponseDto {
    private Long id;
    private String bookingReference;
    private Long userId;
    private Long flightId;
    private Integer baggageCount;
    private Boolean hasPriorityBoarding;
    private BigDecimal ticketPrice;
    private BigDecimal baggagePrice;
    private BigDecimal priorityPrice;
    private BigDecimal totalPrice;
    private String status;
    private LocalDateTime createdAt;
}