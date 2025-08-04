package com.greengear.booking.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.greengear.booking.Entities.Booking;
import java.util.List;



public interface BookingRepository extends JpaRepository<Booking, Long> {
	Optional<Booking> findById(Long id);
	List<Booking> findByRenterId(Long renterId);

}
