package com.example.planazum.events.dto;

import com.example.planazum.events.Tag;
import com.example.planazum.location.dto.LocationDTO;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EventCreateDTO(
        @NotBlank(message = "El campo título no puede estar vacío")
        @Size(max = 200, message = "El campo título solo admite 200 carácteres")
        String title,

        @NotNull(message = "El campo fecha no puede estar vacío")
        @FutureOrPresent(message = "La fecha tiene que ser posterior a hoy")
        LocalDateTime startTime,

        @FutureOrPresent(message = "La fecha tiene que ser posterior a hoy")
        LocalDateTime endTime,

        @Size(max = 4000, message = "El campo descripción solo admite 4000 carácteres")
        String description,

        @PositiveOrZero(message = "El precio debe ser un número positivo")
        BigDecimal price,

        @NotNull(message = "El campo ubicación es obligatorio")
        LocationDTO location,

        @NotNull(message = "El campo etiqueta es obligatorio")
        Tag tag,

        String imageUrl,

        @Positive(message = "La capacidad debe ser un número positivo")
        @Min(1)
        int capacity,

        boolean requiresApproval
) {
}
