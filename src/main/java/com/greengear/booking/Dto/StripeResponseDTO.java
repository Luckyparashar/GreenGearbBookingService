package com.greengear.booking.Dto;

import com.greengear.booking.Entities.BookingStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StripeResponseDTO {
	public StripeResponseDTO(String string) {
		// TODO Auto-generated constructor stub
		this.sessionUrl=string;
	}
	private BookingStatus status;
    private String message;
    private String sessionId;
    private String sessionUrl;
}
