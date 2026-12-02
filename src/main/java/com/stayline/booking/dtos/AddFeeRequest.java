package com.stayline.booking.dtos;

import com.stayline.booking.enums.FeeType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record AddFeeRequest(
        @NotNull FeeType type,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal amount) {
}
