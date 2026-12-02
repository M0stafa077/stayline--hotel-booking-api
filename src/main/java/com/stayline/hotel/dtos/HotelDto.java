package com.stayline.hotel.dtos;

import com.stayline.hotel.Hotel;

import java.util.UUID;

public record HotelDto(UUID id, String name, String city) {

    public static HotelDto of(Hotel hotel) {
        return new HotelDto(hotel.getId(), hotel.getName(), hotel.getCity());
    }
}
