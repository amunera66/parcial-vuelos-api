package com.udea.vuelos.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.udea.vuelos.domain.EstadoVuelo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record VueloRequest(
        @Schema(example = "TO9310")
        @NotBlank(message = "numeroVuelo es obligatorio")
        @Pattern(regexp = "^[A-Za-z0-9]{2}[0-9]{1,4}$", message = "numeroVuelo debe ser código de aerolínea + 1 a 4 dígitos (ej. TO9310)")
        String numeroVuelo,

        @Schema(example = "1")
        @NotNull(message = "aerolineaId es obligatorio")
        @Positive(message = "aerolineaId debe ser positivo")
        Long aerolineaId,

        @Schema(example = "MJC")
        @NotBlank(message = "origen es obligatorio")
        @Pattern(regexp = "^[A-Za-z]{3}$", message = "origen debe ser un código IATA de 3 letras")
        String origen,

        @Schema(example = "CRT")
        @NotBlank(message = "destino es obligatorio")
        @Pattern(regexp = "^[A-Za-z]{3}$", message = "destino debe ser un código IATA de 3 letras")
        String destino,

        @Schema(example = "2026-12-20T08:00:00")
        @NotNull(message = "fechaHoraSalida es obligatoria")
        LocalDateTime fechaHoraSalida,

        @Schema(example = "2026-12-20T09:05:00")
        @NotNull(message = "fechaHoraLlegada es obligatoria")
        LocalDateTime fechaHoraLlegada,

        @Schema(example = "T1")
        @NotBlank(message = "terminal es obligatoria")
        @Size(max = 10, message = "terminal admite máximo 10 caracteres")
        String terminal,

        @Schema(example = "A5")
        @NotBlank(message = "puertaEmbarque es obligatoria")
        @Size(max = 10, message = "puertaEmbarque admite máximo 10 caracteres")
        String puertaEmbarque,

        @Schema(description = "Opcional; por defecto PROGRAMADO", example = "PROGRAMADO")
        EstadoVuelo estado
) {

    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "fechaHoraLlegada debe ser posterior a fechaHoraSalida")
    public boolean isLlegadaPosteriorASalida() {
        return fechaHoraSalida == null || fechaHoraLlegada == null || fechaHoraLlegada.isAfter(fechaHoraSalida);
    }

    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "origen y destino deben ser diferentes")
    public boolean isOrigenDistintoDeDestino() {
        return origen == null || destino == null || !origen.equalsIgnoreCase(destino);
    }
}
