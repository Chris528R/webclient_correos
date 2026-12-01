package com.ipn.mx.correos.controller;

import com.ipn.mx.correos.dto.CorreoRequestDTO;
import com.ipn.mx.correos.dto.RespuestaDTO;
import com.ipn.mx.correos.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints REST para el envio de correos electronicos.
 */
@RestController
@RequestMapping("/api/email")
@Tag(name = "Correos", description = "Envio de correos electronicos con archivo adjunto via SMTP de Gmail")
public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    @Operation(
            summary = "Enviar un correo con archivo adjunto",
            description = """
                    Recibe los datos del correo en formato **multipart/form-data** y lo envia a traves \
                    del servidor SMTP de Gmail. El archivo adjunto es **obligatorio** (PDF, imagen, \
                    documento, etc.) y su tamano maximo es de 20 MB.""")
    @ApiResponse(responseCode = "200", description = "Correo enviado correctamente",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = RespuestaDTO.class),
                    examples = @ExampleObject(value = """
                            {"estado":200,"mensaje":"Correo enviado correctamente",\
                            "destinatario":"destino@gmail.com","archivoAdjunto":"reporte.pdf",\
                            "fecha":"2026-12-01T10:15:30"}""")))
    @ApiResponse(responseCode = "400",
            description = "Datos invalidos: correo mal formado, asunto o cuerpo vacios, o archivo faltante/vacio",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = RespuestaDTO.class),
                    examples = @ExampleObject(value = """
                            {"estado":400,"mensaje":"Datos invalidos -> destinatario: debe tener un formato \
                            de correo valido","destinatario":null,\
                            "archivoAdjunto":null,"fecha":"2026-12-01T10:15:30"}""")))
    @ApiResponse(responseCode = "413", description = "El archivo adjunto supera el tamano maximo (20 MB)",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = RespuestaDTO.class)))
    @ApiResponse(responseCode = "500",
            description = "Error al enviar el correo (credenciales incorrectas o fallo de conexion con el servidor SMTP)",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = RespuestaDTO.class)))
    @PostMapping(value = "/send",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RespuestaDTO> enviarCorreo(@Valid @ModelAttribute CorreoRequestDTO correo) {
        String nombre = emailService.enviarCorreoConAdjunto(correo.destinatario(), correo.asunto(),
                correo.cuerpo(), correo.cuerpoEsHtml(), correo.archivo());
        return ResponseEntity.ok(RespuestaDTO.exito(correo.destinatario(), nombre));
    }
}
