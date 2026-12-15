package com.example.planazum.events.dto;

import com.example.planazum.events.Tag;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EventCreateDTO(
        @NotBlank(message = "Title cannot be blank")
        String title,

        @NotBlank(message = "Start cannot be blank")
        @FutureOrPresent(message = "Date cannot be in the past")
        LocalDateTime startTime,

        @FutureOrPresent(message = "Date cannot be in the past")
        LocalDateTime endTime,

        @Size(max = 200, message = "Description must me 2000 characters or less")
        String description,

        @PositiveOrZero(message = "Price must be a positive number")
        BigDecimal price,

        @NotNull(message = "Tag is required")
        Tag tag,

        String imageUrl,

        @NotBlank(message = "Capacity cannot be blank")
        @Positive(message = "Capacity must be a positive number")
        int capacity,

        boolean requiresApproval
) {
}
