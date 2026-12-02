package com.stayline.api;

import org.springframework.data.domain.Page;

public record PageMeta(int number, int size, long totalElements, int totalPages) {

    public static PageMeta of(Page<?> page) {
        return new PageMeta(page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
