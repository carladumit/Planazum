package com.example.planazum.events.dto;

import com.example.planazum.events.Tag;
import com.example.planazum.location.dto.LocationDTO;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EventCreateDTO(
        @NotBlank(message = "El campo título no puede estar vacío")
        @Size(max = 255)
        String title,

        @NotBlank(message = "El campo fecha no puede estar vacío")
        @FutureOrPresent(message = "La fecha tiene que se posterior a hoy")
        LocalDateTime startTime,

        @FutureOrPresent(message = "La fecha tiene que se posterior a hoy")
        LocalDateTime endTime,

        @Size(max = 2000, message = "El campo descripción solo admite 2000 carácteres")
        String description,

        @PositiveOrZero(message = "El precio debe ser un número positivo")
        BigDecimal price,

        @NotNull(message = "La etiqueta es obligatoria")
        Tag tag,

        String imageUrl,

        @NotBlank(message = "El campo capacidad no puede estar vacío")
        @Positive(message = "La capacidad debe ser un número positivo")
        @Min(1)
        int capacity,

        boolean requiresApproval,

        LocationDTO location
) {
}
