package com.ipn.mx.correos.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * Servicio para el envio de correos electronicos.
 */
public interface EmailService {

    /**
     * Envia un correo con un archivo adjunto.
     *
     * @param destinatario direccion de correo del destinatario
     * @param asunto       asunto del correo
     * @param cuerpo       contenido del mensaje
     * @param esHtml       {@code true} si el cuerpo esta escrito en HTML
     * @param archivo      archivo que se adjunta al correo (obligatorio)
     * @return nombre con el que se adjunto el archivo
     */
    String enviarCorreoConAdjunto(String destinatario, String asunto, String cuerpo,
                                  boolean esHtml, MultipartFile archivo);
}
