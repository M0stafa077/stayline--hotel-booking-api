package com.stayline.hotel.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

public enum RoomType {
    DOUBLE_ROOM("double-room"),
    SEA_VIEW("sea-view"),
    SUITE("suite");

    private final String value;

    RoomType(String value) {
        this.value = value;
    }

    @JsonValue
    public String value() {
        return value;
    }

    @JsonCreator
    public static RoomType of(String value) {
        return Arrays.stream(values())
                .filter(type -> type.value.equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown room type: " + value));
    }
}
