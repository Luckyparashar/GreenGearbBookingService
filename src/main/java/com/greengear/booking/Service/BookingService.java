package com.greengear.booking.Service;

import java.util.List;

import com.greengear.booking.Dto.ApiResponse;
import com.greengear.booking.Dto.BookingDTO;
import com.greengear.booking.Dto.StripeResponseDTO;

public interface BookingService {

	

	StripeResponseDTO doBooking(BookingDTO dto,  Long userId);

	

	List<BookingDTO> getAllBooking(Long renterid);

}
