package com.greengear.booking.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import com.greengear.booking.Dto.BookingDTO;
import com.greengear.booking.Dto.BookingResDTO;
import com.greengear.booking.Dto.EquipmentIdDTO;
import com.greengear.booking.Dto.StripeResponseDTO;
import com.greengear.booking.Entities.Booking;
import com.greengear.booking.Exception.ApiException;
import com.greengear.booking.Repository.BookingRepository;
import com.greengear.booking.Service.BookingServiceImpl;
import com.greengear.booking.Service.PaymentService;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private PaymentService paymentService;

    @InjectMocks
    private BookingServiceImpl bookingService;

    // ✅ Test doBooking success
    @Test
    void testDoBooking_Success() {
        BookingDTO dto = new BookingDTO();
        dto.setEquipmentId(1L);
        Long userId = 100L;
        String token = "jwtToken";

        Booking bookingEntity = new Booking();
        bookingEntity.setId(1L);

        StripeResponseDTO stripeResponse = new StripeResponseDTO("url");

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(Boolean.class))
        ).thenReturn(ResponseEntity.ok(true));

        when(modelMapper.map(dto, Booking.class)).thenReturn(bookingEntity);
        when(paymentService.paymentUrlGenreater(any(Booking.class))).thenReturn(stripeResponse);

        StripeResponseDTO result = bookingService.doBooking(dto, userId, token);

        assertNotNull(result);
        assertEquals("url", result.getSessionUrl());
        verify(bookingRepository).save(any(Booking.class));
    }

    // ✅ Test doBooking failure (equipment not available)
    @Test
    void testDoBooking_Failure_NotAvailable() {
        BookingDTO dto = new BookingDTO();
        dto.setEquipmentId(1L);

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(Boolean.class))
        ).thenReturn(null);

        assertThrows(ApiException.class, () -> bookingService.doBooking(dto, 100L, "jwtToken"));
    }

    // ✅ Test getAllBooking success
    @Test
    void testGetAllBooking_Success() {
        Long userId = 100L;
        Booking booking = new Booking();
        booking.setId(1L);

        when(bookingRepository.findByRenterId(userId)).thenReturn(List.of(booking));
        when(modelMapper.map(any(Booking.class), eq(BookingResDTO.class))).thenReturn(new BookingResDTO());

        List<BookingResDTO> result = bookingService.getAllBooking(userId);

        assertFalse(result.isEmpty());
        verify(bookingRepository).findByRenterId(userId);
    }

    // ✅ Test getAllBooking failure
    @Test
    void testGetAllBooking_NoBookingFound() {
        when(bookingRepository.findByRenterId(anyLong())).thenReturn(Collections.emptyList());

        assertThrows(ApiException.class, () -> bookingService.getAllBooking(200L));
    }

    // ✅ Test getBookingsReletedToOwnerEquip success
    @Test
    void testGetBookingsReletedToOwnerEquip_Success() {
        Long userId = 101L;
        String token = "jwtToken";

        EquipmentIdDTO eq1 = new EquipmentIdDTO(1L);
        EquipmentIdDTO eq2 = new EquipmentIdDTO(2L);

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class))
        ).thenReturn(ResponseEntity.ok(Arrays.asList(eq1, eq2)));

        Booking booking = new Booking();
        booking.setId(10L);

        when(bookingRepository.getBookingsByEquipmentIdsDesc(anyList())).thenReturn(List.of(booking));
        when(modelMapper.map(any(Booking.class), eq(BookingResDTO.class))).thenReturn(new BookingResDTO());

        List<BookingResDTO> result = bookingService.getBookingsReletedToOwnerEquip(userId, token);

        assertFalse(result.isEmpty());
        verify(bookingRepository).getBookingsByEquipmentIdsDesc(anyList());
    }

    // ✅ Test getBookingsReletedToOwnerEquip failure
    @Test
    void testGetBookingsReletedToOwnerEquip_NoBookingFound() {
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class))
        ).thenReturn(ResponseEntity.ok(List.of(new EquipmentIdDTO(1L))));

        when(bookingRepository.getBookingsByEquipmentIdsDesc(anyList())).thenReturn(Collections.emptyList());

        assertThrows(ApiException.class,
                () -> bookingService.getBookingsReletedToOwnerEquip(101L, "jwtToken"));
    }
}
