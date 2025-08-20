package com.greengear.booking.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.greengear.booking.Entities.Booking;



public interface BookingRepository extends JpaRepository<Booking, Long> {
	Optional<Booking> findById(Long id);
	List<Booking> findByRenterId(Long renterId);
	@Query("SELECT b FROM Booking b WHERE b.equipmentId IN :equipmentIds ORDER BY b.createdOn DESC")
	List<Booking> getBookingsByEquipmentIdsDesc( List<Long> equipmentIds);


}
