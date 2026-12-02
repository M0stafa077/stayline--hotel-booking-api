package com.stayline.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID>, JpaSpecificationExecutor<Booking> {

    boolean existsByIdAndUserId(UUID id, UUID userId);

    @Query("""
            select count(b) > 0 from Booking b
            where b.room.id = :roomId and b.status = CONFIRMED and b.checkIn < :checkOut and b.checkOut > :checkIn
            """)
    boolean existsOverlapping(UUID roomId, LocalDate checkIn, LocalDate checkOut);

    @Query("""
            select b from Booking b
            where b.room.id = :roomId and b.status = CONFIRMED and b.checkIn < :to and b.checkOut > :from
            order by b.checkIn
            """)
    List<Booking> findOverlapping(UUID roomId, LocalDate from, LocalDate to);
}
