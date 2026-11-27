package com.udea.vuelos.dto;

import java.time.LocalDateTime;

public record ErrorRespuesta(LocalDateTime timestamp, int status, String error, String mensaje, String path) {
}
