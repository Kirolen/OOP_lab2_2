package com.lowcost.dto.flight;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class FlightPricePreviewDto {
    private Long flightId;
    private BigDecimal currentTicketPrice;
    private Integer baggageCount;
    private BigDecimal baggagePrice;
    private Boolean hasPriorityBoarding;
    private BigDecimal priorityPrice;
    private BigDecimal totalPrice;
}