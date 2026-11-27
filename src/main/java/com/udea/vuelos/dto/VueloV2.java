package com.udea.vuelos.dto;

import com.udea.vuelos.domain.EstadoVuelo;
import org.springframework.hateoas.server.core.Relation;

import java.time.Duration;
import java.time.LocalDateTime;

/** Respuesta de vuelo para X-API-VERSION: 2 (aerolínea anidada y duración en minutos). */
@Relation(itemRelation = "vuelo", collectionRelation = "vuelos")
public record VueloV2(
        Long id,
        String numeroVuelo,
        AerolineaDto aerolinea,
        String origen,
        String destino,
        LocalDateTime fechaHoraSalida,
        LocalDateTime fechaHoraLlegada,
        long duracionMinutos,
        String terminal,
        String puertaEmbarque,
        EstadoVuelo estado,
        LocalDateTime fechaCreacion
) {

    public static VueloV2 desde(VueloDto v) {
        long minutos = Duration.between(v.fechaHoraSalida(), v.fechaHoraLlegada()).toMinutes();
        return new VueloV2(v.id(), v.numeroVuelo(), v.aerolinea(), v.origen(), v.destino(),
                v.fechaHoraSalida(), v.fechaHoraLlegada(), minutos, v.terminal(), v.puertaEmbarque(),
                v.estado(), v.fechaCreacion());
    }
}
