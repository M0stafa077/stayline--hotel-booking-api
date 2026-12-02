package com.stayline.hotel.dtos;

import com.stayline.hotel.Room;
import com.stayline.hotel.enums.RoomType;

import java.math.BigDecimal;
import java.util.UUID;

public record RoomDto(UUID id, UUID hotelId, String number, RoomType type, BigDecimal pricePerNight) {

    public static RoomDto of(Room room) {
        return new RoomDto(room.getId(), room.getHotel().getId(), room.getNumber(), room.getType(), room.getPricePerNight());
    }
}
