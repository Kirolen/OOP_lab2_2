package com.lowcost.dto.booking;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateBookingRequestDto {

    @NotNull(message = "Flight id is required")
    private Long flightId;

    @Min(value = 0, message = "Baggage count must be greater than or equal to 0")
    private Integer baggageCount = 0;

    private Boolean hasPriorityBoarding = false;
}