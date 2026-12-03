package com.stayline.booking;

import com.stayline.api.exception.ResourceNotFoundException;
import com.stayline.booking.dtos.AddFeeRequest;
import com.stayline.booking.dtos.AvailabilityDto;
import com.stayline.booking.dtos.BookingDto;
import com.stayline.booking.dtos.BookingFeeDto;
import com.stayline.booking.dtos.CreateBookingRequest;
import com.stayline.booking.dtos.DateRangeDto;
import com.stayline.booking.exception.BookingAlreadyCancelledException;
import com.stayline.booking.exception.BookingAlreadyConfirmedException;
import com.stayline.booking.exception.BookingNotConfirmedException;
import com.stayline.booking.exception.HoldExpiredException;
import com.stayline.booking.exception.InvalidDateRangeException;
import com.stayline.booking.exception.RoomUnavailableException;
import com.stayline.hotel.Room;
import com.stayline.hotel.RoomRepository;
import com.stayline.security.AuthenticatedUser;
import com.stayline.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingService {

    private static final String EXCLUSION_VIOLATION = "23P01";

    private final BookingRepository bookings;

    private final BookingFeeRepository fees;

    private final RoomRepository rooms;

    private final UserRepository users;

    private final HoldExpiryQueue holdQueue;

    private final HoldProperties holdProperties;

    @Transactional
    public BookingDto create(AuthenticatedUser user, CreateBookingRequest request) {
        Room room = rooms.findForUpdateById(request.roomId()).orElseThrow(() -> new ResourceNotFoundException("room"));
        bookings.expireStaleHolds(room.getId());
        if (bookings.existsOverlapping(room.getId(), request.checkIn(), request.checkOut())) {
            throw new RoomUnavailableException();
        }
        Instant expiresAt = Instant.now().plus(holdProperties.ttl());
        Booking booking = new Booking(room, users.getReferenceById(user.id()), request.checkIn(), request.checkOut(), expiresAt);
        try {
            Booking saved = bookings.saveAndFlush(booking);
            holdQueue.addAfterCommit(saved.getId(), expiresAt);
            return BookingDto.of(saved);
        } catch (DataIntegrityViolationException ex) {
            if (isOverlap(ex)) {
                throw new RoomUnavailableException();
            }
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public Page<BookingDto> list(AuthenticatedUser user, BookingFilter filter, Pageable pageable) {
        BookingFilter scoped = user.isAdmin() ? filter : filter.forUser(user.id());
        return bookings.findAll(scoped.toSpecification(), pageable).map(BookingDto::of);
    }

    @Transactional(readOnly = true)
    public BookingDto get(UUID id) {
        return BookingDto.of(find(id));
    }

    @Transactional
    public BookingDto confirm(UUID id) {
        if (bookings.confirmHold(id) == 1) {
            holdQueue.removeAfterCommit(id);
            return BookingDto.of(find(id));
        }
        throw switch (find(id).getStatus()) {
            case HELD, EXPIRED -> new HoldExpiredException();
            case CONFIRMED -> new BookingAlreadyConfirmedException();
            case CANCELLED -> new BookingAlreadyCancelledException();
        };
    }

    @Transactional
    public BookingDto cancel(UUID id) {
        Booking booking = bookings.findForUpdateById(id).orElseThrow(() -> new ResourceNotFoundException("booking"));
        booking.cancel();
        holdQueue.removeAfterCommit(id);
        return BookingDto.of(booking);
    }

    @Transactional
    public BookingFeeDto addFee(UUID id, AddFeeRequest request) {
        Booking booking = find(id);
        if (!booking.isConfirmed()) {
            throw new BookingNotConfirmedException();
        }
        return BookingFeeDto.of(fees.save(new BookingFee(booking, request.type(), request.amount())));
    }

    @Transactional(readOnly = true)
    public AvailabilityDto availability(UUID roomId, LocalDate from, LocalDate to) {
        if (!to.isAfter(from)) {
            throw new InvalidDateRangeException();
        }
        if (!rooms.existsById(roomId)) {
            throw new ResourceNotFoundException("room");
        }
        var booked = bookings.findOverlapping(roomId, from, to).stream().map(DateRangeDto::of).toList();
        return new AvailabilityDto(roomId, from, to, booked);
    }

    private static boolean isOverlap(DataIntegrityViolationException ex) {
        return NestedExceptionUtils.getMostSpecificCause(ex) instanceof SQLException sql
                && EXCLUSION_VIOLATION.equals(sql.getSQLState());
    }

    private Booking find(UUID id) {
        return bookings.findById(id).orElseThrow(() -> new ResourceNotFoundException("booking"));
    }
}
