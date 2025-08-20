package com.greengear.booking.Dto;

import java.time.LocalDateTime;

import com.greengear.booking.Entities.BookingStatus;

import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class BookingResDTO {

	
    private Long id;
    private String equipmentName;
    private Long noOfDays;
    private double amount;
    private LocalDateTime lastUpdatedOn;
    private BookingStatus status;
    
}
