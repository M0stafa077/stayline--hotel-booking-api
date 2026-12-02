package com.stayline.booking;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BookingFeeRepository extends JpaRepository<BookingFee, UUID> {
}
