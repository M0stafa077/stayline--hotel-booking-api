package com.stayline.booking;

import com.stayline.hotel.Room;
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

    private String guestName;

    private String guestEmail;

    private LocalDate checkIn;

    private LocalDate checkOut;

    private BigDecimal pricePerNight;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    @Column(updatable = false)
    private Instant createdAt;

    public Booking(Room room, String guestName, String guestEmail, LocalDate checkIn, LocalDate checkOut) {
        this.room = room;
        this.guestName = guestName;
        this.guestEmail = guestEmail;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.pricePerNight = room.getPricePerNight();
        this.status = BookingStatus.CONFIRMED;
        this.createdAt = Instant.now();
    }
}
