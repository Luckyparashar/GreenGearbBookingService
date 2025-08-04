package com.greengear.booking.Controller;

import java.io.IOException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.greengear.booking.Exception.ApiException;
import com.greengear.booking.Service.PaymentService;
import com.stripe.exception.SignatureVerificationException;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("ms3/booking/pay")
@AllArgsConstructor
public class PaymentController {
	private final PaymentService paymentService;

	@PostMapping("/webhook")
	public ResponseEntity<?> addPayment(HttpServletRequest request)  {
		
		try {
			System.out.println("euncuncjn");
			return ResponseEntity.ok(paymentService.addPayment(request));
		} catch (SignatureVerificationException e) {
			
			throw new ApiException(e.getMessage());
		} catch (IOException e) {
			
			throw new ApiException(e.getMessage());
		}
		
	}
	
}
