package com.greengear.booking.Dto;

import com.greengear.booking.Entities.BookingStatus;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StripeResponseDTO {
	private BookingStatus status;
    private String message;
    private String sessionId;
    private String sessionUrl;
}
