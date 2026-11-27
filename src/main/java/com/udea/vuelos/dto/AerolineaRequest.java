package com.udea.vuelos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AerolineaRequest(
        @Schema(example = "VH")
        @NotBlank(message = "codigoIata es obligatorio")
        @Pattern(regexp = "^[A-Za-z0-9]{2}$", message = "codigoIata debe tener exactamente 2 caracteres alfanuméricos")
        String codigoIata,

        @Schema(example = "Viva Air")
        @NotBlank(message = "nombre es obligatorio")
        @Size(max = 100, message = "nombre admite máximo 100 caracteres")
        String nombre,

        @Schema(example = "Colombia")
        @NotBlank(message = "pais es obligatorio")
        @Size(max = 60, message = "pais admite máximo 60 caracteres")
        String pais
) {
}
