package com.greengear.booking.Service;

import java.util.List;

import com.greengear.booking.Dto.BookingDTO;
import com.greengear.booking.Dto.BookingResDTO;
import com.greengear.booking.Dto.StripeResponseDTO;

public interface BookingService {

	

	StripeResponseDTO doBooking(BookingDTO dto,  Long userId,String jwtToken);

	

	List<BookingResDTO> getAllBooking(Long renterid);



	List<BookingResDTO> getBookingsReletedToOwnerEquip(Long userId,String token);

}
