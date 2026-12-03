package com.stayline.booking;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID>, JpaSpecificationExecutor<Booking> {

    boolean existsByIdAndUserId(UUID id, UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Booking> findForUpdateById(UUID id);

    @Query("""
            select count(b) > 0 from Booking b
            where b.room.id = :roomId and b.status in (HELD, CONFIRMED) and b.checkIn < :checkOut and b.checkOut > :checkIn
            """)
    boolean existsOverlapping(UUID roomId, LocalDate checkIn, LocalDate checkOut);

    @Query("""
            select b from Booking b
            where b.room.id = :roomId
            and (b.status = CONFIRMED or (b.status = HELD and b.expiresAt > instant))
            and b.checkIn < :to and b.checkOut > :from
            order by b.checkIn
            """)
    List<Booking> findOverlapping(UUID roomId, LocalDate from, LocalDate to);

    @Modifying(clearAutomatically = true)
    @Query(nativeQuery = true, value = """
            UPDATE booking SET status = 'EXPIRED'
            WHERE room_id = :roomId AND status = 'HELD' AND expires_at <= now()
            """)
    int expireStaleHolds(UUID roomId);

    @Modifying(clearAutomatically = true)
    @Query(nativeQuery = true, value = """
            UPDATE booking SET status = 'EXPIRED'
            WHERE id IN (:ids) AND status = 'HELD' AND expires_at <= now()
            """)
    int expireDueHolds(Collection<UUID> ids);

    @Modifying(clearAutomatically = true)
    @Query(nativeQuery = true, value = """
            UPDATE booking SET status = 'CONFIRMED'
            WHERE id = :id AND status = 'HELD' AND expires_at > now()
            """)
    int confirmHold(UUID id);
}
