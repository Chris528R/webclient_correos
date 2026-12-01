package com.ipn.mx.correos.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * Respuesta JSON que regresa el API tanto en exito como en error.
 */
@Schema(description = "Respuesta del API de correos")
public record RespuestaDTO(
        @Schema(description = "Codigo HTTP de la respuesta", example = "200")
        int estado,
        @Schema(description = "Mensaje descriptivo del resultado", example = "Correo enviado correctamente")
        String mensaje,
        @Schema(description = "Destinatario del correo (solo en exito)", example = "destino@gmail.com")
        String destinatario,
        @Schema(description = "Nombre del archivo adjuntado (solo en exito)", example = "reporte.pdf")
        String archivoAdjunto,
        @Schema(description = "Fecha y hora en que se genero la respuesta")
        LocalDateTime fecha) {

    public static RespuestaDTO exito(String destinatario, String archivo) {
        return new RespuestaDTO(200, "Correo enviado correctamente", destinatario, archivo, LocalDateTime.now());
    }

    public static RespuestaDTO error(int estado, String mensaje) {
        return new RespuestaDTO(estado, mensaje, null, null, LocalDateTime.now());
    }
}
