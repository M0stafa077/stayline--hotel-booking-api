package com.stayline.hotel;

import com.stayline.hotel.enums.RoomType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RoomRepository extends JpaRepository<Room, UUID> {

    Page<Room> findByHotelId(UUID hotelId, Pageable pageable);

    Page<Room> findByHotelIdAndType(UUID hotelId, RoomType type, Pageable pageable);
}
