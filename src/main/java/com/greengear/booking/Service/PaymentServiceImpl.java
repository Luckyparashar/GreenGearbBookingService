package com.greengear.booking.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.greengear.booking.Dto.ApiResponse;
import com.greengear.booking.Dto.StripeResponseDTO;
import com.greengear.booking.Entities.Booking;
import com.greengear.booking.Entities.BookingStatus;
import com.greengear.booking.Entities.Payment;
import com.greengear.booking.Repository.BookingRepository;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;


@Service
@Transactional

public class PaymentServiceImpl implements PaymentService {
	 @Value("${payment.secret.key}")
	    private String secretKey;
	 @Value("${webhook.secret.key}")
	 private String webhookSecret;
	 private final BookingRepository bookingRepository;
	 
	 
	public PaymentServiceImpl(BookingRepository bookingRepository) {
		
		this.bookingRepository = bookingRepository;
	}
	@Override
	public StripeResponseDTO paymentUrlGenreater(Booking bookingRequest) {
		

		    //stripe -API
		    //-> productName , amount , quantity , currency
		    //-> return sessionId and url

		            // Set your secret key. Remember to switch to your live secret key in production!
		            Stripe.apiKey = secretKey;

		            // Create a PaymentIntent with the order amount and currency
		            SessionCreateParams.LineItem.PriceData.ProductData productData =
		                    SessionCreateParams.LineItem.PriceData.ProductData.builder()
		                            .setName(bookingRequest.getEquipmentName())
		                            .build();

		            // Create new line item with the above product data and associated price
		            SessionCreateParams.LineItem.PriceData priceData =
		                    SessionCreateParams.LineItem.PriceData.builder()
		                            .setCurrency("INR")
		                            .setUnitAmount((long)(bookingRequest.getAmount()*100))
		                            .setProductData(productData)
		                            .build();

		            // Create new line item with the above price data
		            SessionCreateParams.LineItem lineItem =
		                    SessionCreateParams
		                            .LineItem.builder()
		                            .setQuantity(bookingRequest.getNoOfDays())
		                            .setPriceData(priceData)
		                            .build();

		            // Create new session with the line items
		            SessionCreateParams params =
		                    SessionCreateParams.builder()
		                            .setMode(SessionCreateParams.Mode.PAYMENT)
		                            .setSuccessUrl("http://localhost:3000/bookings")
		                            .setCancelUrl("http://localhost:3000/payment/cancel")
		                            .addLineItem(lineItem)
		                            
		                            .putMetadata("bookingId", bookingRequest.getId().toString()) // very important
		                            .build();
		            // Create new session
		            Session session = null;
		            try {
		                session = Session.create(params);
		                return StripeResponseDTO.builder()
			                    
			                    .status(BookingStatus.CONFIRMED)
			                    .message("Payment session created ")
			                    .sessionId(session.getId())
			                    .sessionUrl(session.getUrl())
			                    .build();
		            } catch (StripeException e) {
		            	return StripeResponseDTO.builder()
			                    
			                    .status(BookingStatus.CANCELLED)
			                    .message("Payment session created ")
			                    .sessionId(session.getId())
			                    .sessionUrl(session.getUrl())
			                    .build();
		            }

		            
		        
		
	}
	@Override

public ApiResponse addPayment(HttpServletRequest request) throws IOException, SignatureVerificationException {
    System.out.println("🔔 Stripe Webhook Received");

    // Read payload from request
    String payload = new Scanner(request.getInputStream(), "UTF-8").useDelimiter("\\A").next();
    String sigHeader = request.getHeader("Stripe-Signature");

    // Verify and construct event
    Event event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
    System.out.println("✅ Stripe event verified: " + event.getType());

    
    if ("checkout.session.completed".equals(event.getType())) {
    	ObjectMapper mapper = new ObjectMapper();

System.out.println(event.getDataObjectDeserializer().getRawJson());
Object rawJson = mapper.readValue(event.getDataObjectDeserializer().getRawJson(), Object.class);
Map<String, Object> jsonMap = (Map<String, Object>) rawJson;
Map<String, Object> metaData = (Map<String, Object>)jsonMap.get("metadata");
System.out.println();
System.out.println();
System.out.println();


   
double doubleValue = ((Number) jsonMap.get("amount_total")).doubleValue();
        Long bookingId = Long.valueOf((String) metaData.get("bookingId")) ;
        Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);
        

        if (!bookingOpt.isPresent())
        	return new ApiResponse("❌ Booking not found for ID: " + bookingId);
            Booking booking = bookingOpt.get();

            Payment payment = new Payment();
            payment.setStripeSessionId((String)jsonMap.get("id"));
            payment.setPaymentStatus("SUCCESS");
            payment.setPaidAmount(doubleValue / 100.0);
            payment.setPaymentDate(LocalDateTime.now());
            payment.setPaymentMethod("CARD");
            payment.setBooking(booking);

            booking.setStatus(BookingStatus.CONFIRMED);
            booking.setPayment(payment);

            bookingRepository.save(booking);
            return new ApiResponse("✅ Payment saved successfully");
         
    

    }
	return new ApiResponse("not save");
    }
    }
