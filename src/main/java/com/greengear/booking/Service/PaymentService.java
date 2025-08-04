package com.greengear.booking.Service;

import java.io.IOException;

import com.greengear.booking.Dto.ApiResponse;
import com.greengear.booking.Dto.StripeResponseDTO;
import com.greengear.booking.Entities.Booking;
import com.stripe.exception.SignatureVerificationException;

import jakarta.servlet.http.HttpServletRequest;

public interface PaymentService {
	 public StripeResponseDTO paymentUrlGenreater(Booking bookingRequest) ;

	public ApiResponse addPayment(HttpServletRequest request)throws IOException,SignatureVerificationException;
}
