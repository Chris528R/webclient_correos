package com.ipn.mx.correos.service.impl;

import com.ipn.mx.correos.exception.ArchivoInvalidoException;
import com.ipn.mx.correos.exception.CorreoException;
import com.ipn.mx.correos.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Implementacion del envio de correos usando JavaMailSender y MimeMessageHelper.
 */
@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);
    private static final String TIPO_POR_DEFECTO = "application/octet-stream";

    private final JavaMailSender mailSender;
    private final String remitente;

    public EmailServiceImpl(JavaMailSender mailSender,
                            @Value("${spring.mail.username:}") String remitente) {
        this.mailSender = mailSender;
        this.remitente = remitente;
    }

    @Override
    public String enviarCorreoConAdjunto(String destinatario, String asunto, String cuerpo,
                                         boolean esHtml, MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ArchivoInvalidoException("El archivo adjunto es obligatorio y no puede estar vacio");
        }
        String nombreArchivo = nombreSeguro(archivo.getOriginalFilename());
        String tipo = archivo.getContentType() != null ? archivo.getContentType() : TIPO_POR_DEFECTO;

        try {
            MimeMessage mensaje = mailSender.createMimeMessage();
            // true = mensaje multipart (necesario para adjuntar archivos)
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, StandardCharsets.UTF_8.name());
            if (StringUtils.hasText(remitente)) {
                helper.setFrom(remitente);
            }
            helper.setTo(destinatario);
            helper.setSubject(asunto);
            helper.setText(cuerpo, esHtml);
            helper.addAttachment(nombreArchivo, new ByteArrayResource(archivo.getBytes()), tipo);

            mailSender.send(mensaje);
            log.info("Correo enviado a {} con el adjunto '{}' ({} bytes)", destinatario, nombreArchivo, archivo.getSize());
            return nombreArchivo;
        } catch (MessagingException | IOException | MailException e) {
            throw new CorreoException("No fue posible enviar el correo: " + e.getMessage(), e);
        }
    }

    /** Elimina rutas del nombre original para evitar nombres manipulados. */
    private static String nombreSeguro(String original) {
        String nombre = StringUtils.getFilename(StringUtils.cleanPath(original == null ? "" : original));
        return StringUtils.hasText(nombre) ? nombre : "adjunto";
    }
}
