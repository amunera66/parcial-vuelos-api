package com.udea.vuelos.dto;

import com.udea.vuelos.domain.EstadoVuelo;
import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDateTime;

/** Respuesta de vuelo para X-API-VERSION: 1 (aerolínea como código IATA). */
@Relation(itemRelation = "vuelo", collectionRelation = "vuelos")
public record VueloV1(
        Long id,
        String numeroVuelo,
        String aerolinea,
        String origen,
        String destino,
        LocalDateTime fechaHoraSalida,
        LocalDateTime fechaHoraLlegada,
        String terminal,
        String puertaEmbarque,
        EstadoVuelo estado
) {

    public static VueloV1 desde(VueloDto v) {
        return new VueloV1(v.id(), v.numeroVuelo(), v.aerolinea().codigoIata(), v.origen(), v.destino(),
                v.fechaHoraSalida(), v.fechaHoraLlegada(), v.terminal(), v.puertaEmbarque(), v.estado());
    }
}
