package com.stayline.booking;

import com.stayline.api.ApiResponse;
import com.stayline.api.Sorting;
import com.stayline.booking.dtos.AddFeeRequest;
import com.stayline.booking.dtos.BookingDto;
import com.stayline.booking.dtos.BookingFeeDto;
import com.stayline.booking.dtos.CreateBookingRequest;
import com.stayline.booking.enums.BookingStatus;
import com.stayline.security.AuthenticatedUser;
import com.stayline.security.annotations.AdminOnly;
import com.stayline.security.annotations.Authenticated;
import com.stayline.security.annotations.BookingOwnerOrAdmin;
import com.stayline.security.annotations.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.SortDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {

    private static final Set<String> SORTABLE = Set.of("checkIn", "checkOut", "status", "createdAt");

    private final BookingService bookingService;

    @PostMapping
    @Authenticated
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<BookingDto> create(
            @CurrentUser AuthenticatedUser user,
            @Valid @RequestBody CreateBookingRequest request
    ) {
        return ApiResponse.ok(bookingService.create(user, request));
    }

    @GetMapping
    @Authenticated
    public ApiResponse<List<BookingDto>> list(
            @CurrentUser AuthenticatedUser user,
            @RequestParam(required = false) UUID roomId,
            @RequestParam(required = false) BookingStatus status,
            @RequestParam(required = false) UUID userId,
            @SortDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Sorting.requireAllowed(pageable, SORTABLE);
        return ApiResponse.page(bookingService.list(user, new BookingFilter(roomId, status, userId), pageable));
    }

    @GetMapping("/{id}")
    @BookingOwnerOrAdmin
    public ApiResponse<BookingDto> get(@PathVariable UUID id) {
        return ApiResponse.ok(bookingService.get(id));
    }

    @PostMapping("/{id}/confirm")
    @AdminOnly
    public ApiResponse<BookingDto> confirm(@PathVariable UUID id) {
        return ApiResponse.ok(bookingService.confirm(id));
    }

    @DeleteMapping("/{id}")
    @BookingOwnerOrAdmin
    public ApiResponse<BookingDto> cancel(@PathVariable UUID id) {
        return ApiResponse.ok(bookingService.cancel(id));
    }

    @PostMapping("/{id}/fees")
    @AdminOnly
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<BookingFeeDto> addFee(
            @PathVariable UUID id,
            @Valid @RequestBody AddFeeRequest request
    ) {
        return ApiResponse.ok(bookingService.addFee(id, request));
    }
}
