package com.example.planazum.events.dto;

import com.example.planazum.events.Tag;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EventFilterDTO(
        String search,
        Tag tag,
        String city,
        String locationName,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        Boolean free,
        LocalDateTime startFrom,
        LocalDateTime startTo,
        Boolean upcoming,
        Boolean requiresApproval
) {}