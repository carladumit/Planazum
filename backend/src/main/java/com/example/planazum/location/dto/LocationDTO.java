package com.example.planazum.location.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

public record LocationDTO(
        @NotBlank (message = "El campo ubicación no puede estar vacío")
        String name,

        @NotBlank (message = "El campo dirección no puede estar vacío")
        String address,

        String city,

        @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,

        @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude,

        String placeId
) {
}
