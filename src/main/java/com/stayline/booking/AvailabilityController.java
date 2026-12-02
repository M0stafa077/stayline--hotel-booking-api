package com.stayline.booking;

import com.stayline.api.ApiResponse;
import com.stayline.booking.dtos.AvailabilityDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class AvailabilityController {

    private final BookingService bookingService;

    @GetMapping("/rooms/{id}/availability")
    public ApiResponse<AvailabilityDto> availability(@PathVariable UUID id, @RequestParam LocalDate from, @RequestParam LocalDate to) {
        return ApiResponse.ok(bookingService.availability(id, from, to));
    }
}
