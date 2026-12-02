package com.stayline.hotel;

import com.stayline.api.ApiResponse;
import com.stayline.api.Sorting;
import com.stayline.api.exception.ResourceNotFoundException;
import com.stayline.hotel.dtos.HotelDto;
import com.stayline.hotel.dtos.RoomDto;
import com.stayline.hotel.enums.RoomType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.SortDefault;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/hotels")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HotelController {

    private static final Set<String> HOTEL_SORTABLE = Set.of("name", "city");

    private static final Set<String> ROOM_SORTABLE = Set.of("number", "type", "pricePerNight");

    private final HotelRepository hotels;

    private final RoomRepository rooms;

    @GetMapping
    public ApiResponse<List<HotelDto>> list(@RequestParam(required = false) String city, @SortDefault("name") Pageable pageable) {
        Sorting.requireAllowed(pageable, HOTEL_SORTABLE);
        Page<Hotel> page = city == null ? hotels.findAll(pageable) : hotels.findByCityIgnoreCase(city.strip(), pageable);
        return ApiResponse.page(page.map(HotelDto::of));
    }

    @GetMapping("/{id}/rooms")
    public ApiResponse<List<RoomDto>> rooms(@PathVariable UUID id, @RequestParam(required = false) RoomType type, @SortDefault("number") Pageable pageable) {
        Sorting.requireAllowed(pageable, ROOM_SORTABLE);
        if (!hotels.existsById(id)) {
            throw new ResourceNotFoundException("hotel");
        }
        Page<Room> page = type == null ? rooms.findByHotelId(id, pageable) : rooms.findByHotelIdAndType(id, type, pageable);
        return ApiResponse.page(page.map(RoomDto::of));
    }
}
