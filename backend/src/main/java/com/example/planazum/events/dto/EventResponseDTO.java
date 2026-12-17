package com.example.planazum.events.dto;

import com.example.planazum.events.Tag;
import com.example.planazum.location.dto.LocationDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EventResponseDTO(
        Long id,
        String title,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String description,
        BigDecimal price,
        LocationDTO location,
        Tag tag,
        String imageUrl,
        int capacity,
        boolean requiresApproval
) {
}
