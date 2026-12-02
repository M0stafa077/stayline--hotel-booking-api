package com.stayline.booking;

import com.stayline.booking.enums.FeeType;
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
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BookingFee {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Booking booking;

    @Enumerated(EnumType.STRING)
    private FeeType type;

    private BigDecimal amount;

    @Column(updatable = false)
    private Instant createdAt;

    public BookingFee(Booking booking, FeeType type, BigDecimal amount) {
        this.booking = booking;
        this.type = type;
        this.amount = amount;
        this.createdAt = Instant.now();
    }
}
