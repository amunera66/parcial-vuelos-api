package com.udea.vuelos.dto;

import java.util.ArrayList;
import java.util.List;

/** Página serializable para Redis (no se cachea Page/PageImpl directamente). */
public record PaginaAerolineas(List<AerolineaDto> contenido, int pagina, int tamano, long totalElementos) {

    public PaginaAerolineas {
        contenido = new ArrayList<>(contenido);
    }
}
