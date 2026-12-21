package com.example.planazum.events;

import com.example.planazum.events.dto.EventFilterDTO;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class EventSpecification {

    private EventSpecification() {}

    public static Specification<Event> fromFilter(EventFilterDTO f) {
        return Specification
                .where(textContains(f.search()))
                .and(hasTag(f.tag()))
                .and(cityEquals(f.city()))
                .and(locationNameContains(f.locationName()))
                .and(priceAtLeast(f.minPrice()))
                .and(priceAtMost(f.maxPrice()))
                .and(isFree(f.free()))
                .and(startsAfter(f.startFrom()))
                .and(startsBefore(f.startTo()))
                .and(isUpcoming(f.upcoming()))
                .and(requiresApproval(f.requiresApproval()));
    }

    static Specification<Event> textContains(String text) {
        if (!StringUtils.hasText(text)) return Specification.unrestricted();
        String pattern = "%" + escapeLike(text.trim().toLowerCase()) + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("title")), pattern, '\\'),
                cb.like(cb.lower(root.get("description")), pattern, '\\')
        );
    }

    static Specification<Event> hasTag(Tag tag) {
        return tag == null ?  Specification.unrestricted()
                : (root, query, cb) -> cb.equal(root.get("tag"), tag);
    }

    static Specification<Event> cityEquals(String city) {
        if (!StringUtils.hasText(city)) return Specification.unrestricted();
        return (root, query, cb) -> cb.equal(
                cb.lower(root.get("location").get("city")), city.trim().toLowerCase());
    }

    static Specification<Event> locationNameContains(String name) {
        if (!StringUtils.hasText(name)) return Specification.unrestricted();
        String pattern = "%" + escapeLike(name.trim().toLowerCase()) + "%";
        return (root, query, cb) -> cb.like(
                cb.lower(root.get("location").get("name")), pattern, '\\');
    }

    static Specification<Event> priceAtLeast(BigDecimal min) {
        return min == null ? Specification.unrestricted()
                : (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), min);
    }

    static Specification<Event> priceAtMost(BigDecimal max) {
        return max == null ? Specification.unrestricted()
                : (root, query, cb) -> cb.lessThanOrEqualTo(root.get("price"), max);
    }

    static Specification<Event> isFree(Boolean free) {
        if (free == null) return Specification.unrestricted();
        return (root, query, cb) -> free
                ? cb.equal(root.get("price"), BigDecimal.ZERO)
                : cb.greaterThan(root.get("price"), BigDecimal.ZERO);
    }

    static Specification<Event> startsAfter(LocalDateTime from) {
        return from == null ? Specification.unrestricted()
                : (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("startTime"), from);
    }

    static Specification<Event> startsBefore(LocalDateTime to) {
        return to == null ? Specification.unrestricted()
                : (root, query, cb) -> cb.lessThanOrEqualTo(root.get("startTime"), to);
    }

    static Specification<Event> isUpcoming(Boolean upcoming) {
        if (upcoming == null || !upcoming) return Specification.unrestricted();
        return (root, query, cb) -> cb.greaterThan(root.get("startTime"), LocalDateTime.now());
    }

    static Specification<Event> requiresApproval(Boolean value) {
        return value == null ? Specification.unrestricted()
                : (root, query, cb) -> cb.equal(root.get("requiresApproval"), value);
    }

    /** Escapa % y _ para que el usuario no inyecte comodines en el LIKE. */
    private static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}