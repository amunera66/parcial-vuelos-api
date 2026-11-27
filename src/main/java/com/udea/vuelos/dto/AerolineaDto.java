package com.udea.vuelos.dto;

import com.udea.vuelos.domain.Aerolinea;
import org.springframework.hateoas.server.core.Relation;

/** Representación de salida de una aerolínea (también se guarda en caché). */
@Relation(itemRelation = "aerolinea", collectionRelation = "aerolineas")
public record AerolineaDto(Long id, String codigoIata, String nombre, String pais) {

    public static AerolineaDto desde(Aerolinea a) {
        return new AerolineaDto(a.getId(), a.getCodigoIata(), a.getNombre(), a.getPais());
    }
}
