package com.ipn.mx.correos.exception;

import com.ipn.mx.correos.dto.RespuestaDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.util.stream.Collectors;

/**
 * Traduce las excepciones a respuestas JSON con el codigo HTTP adecuado.
 */
@RestControllerAdvice
public class ManejadorGlobalExcepciones {

    private static final Logger log = LoggerFactory.getLogger(ManejadorGlobalExcepciones.class);

    /** 400: algun parametro no cumple las validaciones (correo invalido, asunto vacio, etc.). */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<RespuestaDTO> validacion(HandlerMethodValidationException ex) {
        String detalle = ex.getParameterValidationResults().stream()
                .flatMap(r -> r.getResolvableErrors().stream()
                        .map(e -> r.getMethodParameter().getParameterName() + ": " + e.getDefaultMessage()))
                .collect(Collectors.joining("; "));
        return respuesta(HttpStatus.BAD_REQUEST, "Datos invalidos -> " + detalle);
    }

    /** 400: el formulario no cumple las validaciones del DTO (correo invalido, campos vacios, archivo faltante). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RespuestaDTO> formularioInvalido(MethodArgumentNotValidException ex) {
        String detalle = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining("; "));
        return respuesta(HttpStatus.BAD_REQUEST, "Datos invalidos -> " + detalle);
    }

    /** 400: falta el archivo adjunto o algun campo obligatorio. */
    @ExceptionHandler({MissingServletRequestPartException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<RespuestaDTO> faltante(Exception ex) {
        return respuesta(HttpStatus.BAD_REQUEST, "Falta un parametro obligatorio: " + ex.getMessage());
    }

    /** 400: el archivo adjunto esta vacio. */
    @ExceptionHandler(ArchivoInvalidoException.class)
    public ResponseEntity<RespuestaDTO> archivoInvalido(ArchivoInvalidoException ex) {
        return respuesta(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /** 413: el archivo supera el tamano maximo configurado. */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<RespuestaDTO> tamanoExcedido(MaxUploadSizeExceededException ex) {
        return respuesta(HttpStatus.CONTENT_TOO_LARGE, "El archivo adjunto supera el tamano maximo permitido (20 MB)");
    }

    /** 500: error al construir o enviar el correo (credenciales, conexion SMTP, etc.). */
    @ExceptionHandler(CorreoException.class)
    public ResponseEntity<RespuestaDTO> errorCorreo(CorreoException ex) {
        log.error("Error al enviar el correo", ex);
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
    }

    private static ResponseEntity<RespuestaDTO> respuesta(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(RespuestaDTO.error(estado.value(), mensaje));
    }
}
