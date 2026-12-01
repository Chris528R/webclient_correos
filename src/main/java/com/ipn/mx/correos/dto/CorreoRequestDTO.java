package com.ipn.mx.correos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

/**
 * Datos del formulario multipart/form-data que recibe el endpoint de envio.
 */
@Schema(description = "Formulario para enviar un correo con archivo adjunto")
public record CorreoRequestDTO(

        @Schema(description = "Direccion de correo del destinatario",
                example = "destino@gmail.com", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "es obligatorio")
        @Email(message = "debe tener un formato de correo valido")
        String destinatario,

        @Schema(description = "Asunto del correo (maximo 200 caracteres)",
                example = "Practica de envio de correos", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "es obligatorio")
        @Size(max = 200, message = "no debe exceder 200 caracteres")
        String asunto,

        @Schema(description = "Cuerpo del mensaje, en texto plano o HTML",
                example = "Hola, te comparto el archivo adjunto.", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "es obligatorio")
        String cuerpo,

        @Schema(description = "Indica si el cuerpo esta escrito en HTML", defaultValue = "false")
        Boolean esHtml,

        @Schema(description = "Archivo que se adjunta al correo (PDF, imagen, etc.). Maximo 20 MB.",
                type = "string", format = "binary", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "es obligatorio")
        MultipartFile archivo) {

    /** El cuerpo se interpreta como texto plano si no se indica lo contrario. */
    public boolean cuerpoEsHtml() {
        return Boolean.TRUE.equals(esHtml);
    }
}
