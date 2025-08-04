package com.greengear.booking.Dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReviewDTO {

	 private Long id;
	    private int rating;
	    private String description;
	    private Long equipmentId;
	    private Long userId;
}
