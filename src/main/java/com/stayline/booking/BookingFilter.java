package com.stayline.booking;

import com.stayline.booking.enums.BookingStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record BookingFilter(UUID roomId, BookingStatus status, UUID userId) {

    public BookingFilter forUser(UUID ownerId) {
        return new BookingFilter(roomId, status, ownerId);
    }

    public Specification<Booking> toSpecification() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (roomId != null) {
                predicates.add(cb.equal(root.get("room").get("id"), roomId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (userId != null) {
                predicates.add(cb.equal(root.get("user").get("id"), userId));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
