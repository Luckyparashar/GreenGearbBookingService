package com.greengear.booking.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.greengear.booking.Dto.BookingDTO;
import com.greengear.booking.Dto.CustomUserPrincipal;
import com.greengear.booking.Service.BookingService;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController
@RequestMapping("ms3/booking")
@AllArgsConstructor
public class BookingController {
	private final BookingService bookingService;

	@GetMapping
	public ResponseEntity<?> getBookingDetails(@AuthenticationPrincipal CustomUserPrincipal details) {
		
		return ResponseEntity.ok(bookingService.getAllBooking(details.getUserId()));
	}
	@PostMapping
	public ResponseEntity<?> booking(@RequestBody BookingDTO entity,@AuthenticationPrincipal CustomUserPrincipal details) {
		
		System.out.println(entity.getAmount()+entity.getNoOfDays()+entity.getEquipmentId()+entity.getEquipmentName());
		
		return ResponseEntity.status(HttpStatus.ACCEPTED).body(bookingService.doBooking(entity,  details.getUserId()));
	}
	
	

}
