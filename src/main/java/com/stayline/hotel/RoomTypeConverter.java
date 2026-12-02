package com.stayline.hotel;

import com.stayline.hotel.enums.RoomType;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class RoomTypeConverter implements Converter<String, RoomType> {

    @Override
    public RoomType convert(String source) {
        return RoomType.of(source);
    }
}
