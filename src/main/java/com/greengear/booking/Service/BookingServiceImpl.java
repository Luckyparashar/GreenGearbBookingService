package com.greengear.booking.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.greengear.booking.Dto.BookingDTO;
import com.greengear.booking.Dto.BookingResDTO;
import com.greengear.booking.Dto.EquipmentIdDTO;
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
public StripeResponseDTO doBooking(BookingDTO dto,  Long userId,String jwtToken) {
	//call Equipment service to check product Availability
	
	String url = "http://GreanGearEquipement/ms2/equipment/"+dto.getEquipmentId()+"/avl";

    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(jwtToken);
    headers.setContentType(MediaType.APPLICATION_JSON);

    HttpEntity<String> entity=new HttpEntity<>(null,headers);

    ResponseEntity<Boolean> object  = restTemplate.exchange(
        url,
        HttpMethod.GET,
        entity,
        Boolean.class
    );
	
	
	if(object==null)
		throw new ApiException("product not Available");
	Booking booked = modelMapper.map(dto, Booking.class);
	booked.setStatus(BookingStatus.PENDING);
	booked.setBookingDate(LocalDate.now());
	booked.setRenterId(userId);
	bookingRepository.save(booked);
	return paymentService.paymentUrlGenreater(booked);
	
}

@Override
public List<BookingResDTO> getAllBooking(Long id) {
	List<Booking> allbooking = bookingRepository.findByRenterId(id);
	if(allbooking.isEmpty())
		throw new ApiException("No Booking found");
	return allbooking.stream().map(booking->modelMapper.map(booking, BookingResDTO.class)).toList();
}

@Override
public List<BookingResDTO> getBookingsReletedToOwnerEquip(Long userId,String token) {

	String url = "http://GreanGearEquipement/ms2/equipment/myequipment/ids";
System.out.println(token);
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(token);
   ;
    headers.setContentType(MediaType.APPLICATION_JSON);

    HttpEntity<String> entity=new HttpEntity<>(null,headers);
    
    ResponseEntity<List<EquipmentIdDTO>> response  = restTemplate.exchange(
        url,
        HttpMethod.GET,
        entity,
        new ParameterizedTypeReference<List<EquipmentIdDTO>>() {}
    );
    List<EquipmentIdDTO> equipmentIds = response.getBody();
    List<Long> ids = equipmentIds
    	    .stream()
    	    .map(e->e.getId())
    	    .distinct() // Optional: avoid duplicate equipment calls
    	    .collect(Collectors.toList());
	List<Booking> allbooking = bookingRepository.getBookingsByEquipmentIdsDesc(ids);
	if(allbooking.isEmpty())
		throw new ApiException("No Booking found");
	return allbooking.stream().map(booking->modelMapper.map(booking, BookingResDTO.class)).toList();
}


	

}
