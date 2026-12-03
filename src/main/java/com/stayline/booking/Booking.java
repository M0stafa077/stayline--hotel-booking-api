package com.stayline.booking;

import com.stayline.booking.enums.BookingStatus;
import com.stayline.booking.exception.BookingAlreadyCancelledException;
import com.stayline.booking.exception.HoldExpiredException;
import com.stayline.hotel.Room;
import com.stayline.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Booking {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;

    private LocalDate checkIn;

    private LocalDate checkOut;

    private BigDecimal pricePerNight;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    @Column(updatable = false)
    private Instant createdAt;

    private Instant expiresAt;

    public Booking(Room room, User user, LocalDate checkIn, LocalDate checkOut, Instant expiresAt) {
        this.room = room;
        this.user = user;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.pricePerNight = room.getPricePerNight();
        this.status = BookingStatus.HELD;
        this.createdAt = Instant.now();
        this.expiresAt = expiresAt;
    }

    public boolean isConfirmed() {
        return status == BookingStatus.CONFIRMED;
    }

    public boolean isCancelled() {
        return status == BookingStatus.CANCELLED;
    }

    public void cancel() {
        if (isCancelled()) {
            throw new BookingAlreadyCancelledException();
        }
        if (status == BookingStatus.EXPIRED) {
            throw new HoldExpiredException();
        }
        status = BookingStatus.CANCELLED;
    }
}
