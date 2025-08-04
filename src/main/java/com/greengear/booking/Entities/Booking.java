package com.greengear.booking.Entities;

import java.time.LocalDate;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name="bookings")
public class Booking extends BaseEntity {

   

    private Long renterId;
    private Long equipmentId;

    private String equipmentName;
    
    private Long noOfDays;

    private double amount;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    private LocalDate bookingDate;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL)
    private Payment payment;
  


	public Booking(Long equipment,  BookingStatus status,Long renterId,Long noOfDay,String equipmentName, double amount) {
		super();
		this.equipmentId = equipment;
		this.amount=amount;
		this.status = status;
		this.renterId=renterId;
		this.equipmentName=equipmentName;
		this.noOfDays=noOfDay;
	}

    
}
