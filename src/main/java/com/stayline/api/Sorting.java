package com.stayline.api;

import com.stayline.api.exception.ApiException;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

import java.util.Set;

public final class Sorting {

    private Sorting() {
    }

    public static void requireAllowed(Pageable pageable, Set<String> allowed) {
        for (Sort.Order order : pageable.getSort()) {
            if (!allowed.contains(order.getProperty())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_SORT", "Cannot sort by '" + order.getProperty() + "'");
            }
        }
    }
}
