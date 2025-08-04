package com.greengear.booking.Dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class BookingDTO {

	
    private Long equipmentId;
    private String equipmentName;
    private Long noOfDays;
    private double amount;
    private LocalDateTime lastUpdatedOn;
}
