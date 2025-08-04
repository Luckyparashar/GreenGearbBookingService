package com.greengear.booking.Dto;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class PaymentDTO {

	 private Long id;
	    private LocalDate paymentDate;
	    private double amount;
}
