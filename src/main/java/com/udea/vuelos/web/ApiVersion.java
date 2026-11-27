package com.udea.vuelos.web;

import com.udea.vuelos.exception.VersionApiException;

/** Versionamiento por header personalizado X-API-VERSION. */
public final class ApiVersion {

    public static final String HEADER = "X-API-VERSION";
    public static final String DESCRIPCION = "Versión de la API. Valores soportados: 1 y 2 (obligatorio)";

    private ApiVersion() {
    }

    public static int resolver(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new VersionApiException("Falta el header " + HEADER + ". Versiones soportadas: 1, 2");
        }
        return switch (valor.trim()) {
            case "1" -> 1;
            case "2" -> 2;
            default -> throw new VersionApiException(
                    "Versión de API no soportada: '" + valor.trim() + "'. Versiones soportadas: 1, 2");
        };
    }
}
