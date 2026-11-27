package com.udea.vuelos.dto;

import java.util.ArrayList;
import java.util.List;

/** Página serializable para Redis (no se cachea Page/PageImpl directamente). */
public record PaginaVuelos(List<VueloDto> contenido, int pagina, int tamano, long totalElementos) {

    public PaginaVuelos {
        contenido = new ArrayList<>(contenido);
    }
}
