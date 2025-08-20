package com.greengear.booking.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.greengear.booking.Dto.BookingDTO;
import com.greengear.booking.Dto.CustomUserPrincipal;
import com.greengear.booking.Service.BookingService;

import lombok.AllArgsConstructor;



@RestController
@RequestMapping("ms3/booking")
@AllArgsConstructor
public class BookingController {
	private final BookingService bookingService;

	@GetMapping
	public ResponseEntity<?> getAllBookingDetailsByUser(@AuthenticationPrincipal CustomUserPrincipal details) {
		
		return ResponseEntity.ok(bookingService.getAllBooking(details.getUserId()));
	}
	@PostMapping
	public ResponseEntity<?> booking(@RequestBody BookingDTO entity,@AuthenticationPrincipal CustomUserPrincipal details,@RequestHeader("Authorization") String authHeader) {
		
		String jwtToken = authHeader.replace("Bearer ", "");
		
		return ResponseEntity.status(HttpStatus.ACCEPTED).body(bookingService.doBooking(entity,  details.getUserId(),jwtToken));
	}
	@GetMapping("/owner")
	public ResponseEntity<?> getBookingsReletedToOwnerEquip(@AuthenticationPrincipal CustomUserPrincipal details,@RequestHeader("Authorization") String authHeader) {
		String jwtToken = authHeader.replace("Bearer ", "");
		return ResponseEntity.ok(bookingService.getBookingsReletedToOwnerEquip(details.getUserId(),jwtToken));
	}
	

}
