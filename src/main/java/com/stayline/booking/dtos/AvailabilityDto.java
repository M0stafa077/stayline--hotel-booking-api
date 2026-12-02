package com.stayline.booking.dtos;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record AvailabilityDto(UUID roomId, LocalDate from, LocalDate to, List<DateRangeDto> booked) {
}
