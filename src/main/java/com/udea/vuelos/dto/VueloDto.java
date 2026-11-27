package com.udea.vuelos.dto;

import com.udea.vuelos.domain.EstadoVuelo;
import com.udea.vuelos.domain.ProgramacionVuelo;

import java.time.LocalDateTime;

/** Vista interna de un vuelo que devuelve el servicio y se guarda en caché. */
public record VueloDto(
        Long id,
        String numeroVuelo,
        AerolineaDto aerolinea,
        String origen,
        String destino,
        LocalDateTime fechaHoraSalida,
        LocalDateTime fechaHoraLlegada,
        String terminal,
        String puertaEmbarque,
        EstadoVuelo estado,
        LocalDateTime fechaCreacion
) {

    public static VueloDto desde(ProgramacionVuelo v) {
        return new VueloDto(v.getId(), v.getNumeroVuelo(), AerolineaDto.desde(v.getAerolinea()),
                v.getOrigen(), v.getDestino(), v.getFechaHoraSalida(), v.getFechaHoraLlegada(),
                v.getTerminal(), v.getPuertaEmbarque(), v.getEstado(), v.getFechaCreacion());
    }
}
