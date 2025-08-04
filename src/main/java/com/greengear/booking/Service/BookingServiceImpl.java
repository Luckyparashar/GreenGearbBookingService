package com.greengear.booking.Service;

import java.time.LocalDate;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.greengear.booking.Dto.BookingDTO;
import com.greengear.booking.Dto.StripeResponseDTO;
import com.greengear.booking.Entities.Booking;
import com.greengear.booking.Entities.BookingStatus;
import com.greengear.booking.Exception.ApiException;
import com.greengear.booking.Repository.BookingRepository;

import lombok.AllArgsConstructor;
@Service
@Transactional
@AllArgsConstructor
public class BookingServiceImpl implements BookingService {
private final BookingRepository bookingRepository;
private final ModelMapper modelMapper;
private final RestTemplate restTemplate;
private final PaymentService paymentService;

@Override
public StripeResponseDTO doBooking(BookingDTO dto,  Long userId) {
	//call Equipment service to check product Availability
	Boolean object = restTemplate.getForObject("http://GreanGearEquipement:9191/ms2/equipment/1/avl", Boolean.class);
	if(!object)
		throw new ApiException("product not Available");
	Booking booked = modelMapper.map(dto, Booking.class);
	booked.setStatus(BookingStatus.PENDING);
	booked.setBookingDate(LocalDate.now());
	booked.setRenterId(userId);
	bookingRepository.save(booked);
	return paymentService.paymentUrlGenreater(booked);
	
}

@Override
public List<BookingDTO> getAllBooking(Long id) {
	List<Booking> allbooking = bookingRepository.findByRenterId(id);
	if(allbooking.isEmpty())
		throw new ApiException("No Booking found");
	return allbooking.stream().map(booking->modelMapper.map(booking, BookingDTO.class)).toList();
}


	

}
