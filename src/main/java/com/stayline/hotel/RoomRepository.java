package com.stayline.hotel;

import com.stayline.hotel.enums.RoomType;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;
import java.util.UUID;

public interface RoomRepository extends JpaRepository<Room, UUID> {

    Page<Room> findByHotelId(UUID hotelId, Pageable pageable);

    Page<Room> findByHotelIdAndType(UUID hotelId, RoomType type, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Room> findForUpdateById(UUID id);
}
