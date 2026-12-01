package com.ipn.mx.correos.service;

import com.ipn.mx.correos.exception.ArchivoInvalidoException;
import com.ipn.mx.correos.exception.CorreoException;
import com.ipn.mx.correos.service.impl.EmailServiceImpl;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EmailServiceImplTest {

    private JavaMailSender mailSender;
    private EmailService service;
    private final MockMultipartFile pdf =
            new MockMultipartFile("archivo", "reporte.pdf", "application/pdf", "%PDF-1.4 prueba".getBytes());

    @BeforeEach
    void setUp() {
        mailSender = mock(JavaMailSender.class);
        when(mailSender.createMimeMessage()).thenReturn(new MimeMessage(Session.getInstance(new Properties())));
        service = new EmailServiceImpl(mailSender, "remitente@gmail.com");
    }

    @Test
    void construyeElCorreoConAdjunto() throws Exception {
        String nombre = service.enviarCorreoConAdjunto("destino@gmail.com", "Asunto", "Cuerpo", false, pdf);

        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender).send(captor.capture());
        MimeMessage enviado = captor.getValue();
        enviado.saveChanges();

        assertThat(nombre).isEqualTo("reporte.pdf");
        assertThat(enviado.getSubject()).isEqualTo("Asunto");
        assertThat(enviado.getFrom()[0]).hasToString("remitente@gmail.com");
        assertThat(enviado.getAllRecipients()[0]).hasToString("destino@gmail.com");
        assertThat(buscarAdjunto((Multipart) enviado.getContent())).isEqualTo("reporte.pdf");
    }

    @Test
    void eliminaRutasDelNombreDelArchivo() {
        MockMultipartFile conRuta = new MockMultipartFile("archivo", "../../etc/foto.png", null, new byte[]{1, 2, 3});
        assertThat(service.enviarCorreoConAdjunto("destino@gmail.com", "A", "C", true, conRuta)).isEqualTo("foto.png");
    }

    @Test
    void rechazaArchivoVacio() {
        MockMultipartFile vacio = new MockMultipartFile("archivo", "vacio.txt", "text/plain", new byte[0]);
        assertThatThrownBy(() -> service.enviarCorreoConAdjunto("destino@gmail.com", "A", "C", false, vacio))
                .isInstanceOf(ArchivoInvalidoException.class);
        verify(mailSender, never()).send(any(MimeMessage.class));
    }

    @Test
    void envuelveErroresDeSmtp() {
        doThrow(new MailSendException("535 Authentication failed")).when(mailSender).send(any(MimeMessage.class));
        assertThatThrownBy(() -> service.enviarCorreoConAdjunto("destino@gmail.com", "A", "C", false, pdf))
                .isInstanceOf(CorreoException.class)
                .hasMessageContaining("535");
    }

    /** Recorre las partes del mensaje y regresa el nombre del primer adjunto. */
    private static String buscarAdjunto(Multipart multipart) throws Exception {
        for (int i = 0; i < multipart.getCount(); i++) {
            Part parte = multipart.getBodyPart(i);
            if (Part.ATTACHMENT.equalsIgnoreCase(parte.getDisposition())) {
                return parte.getFileName();
            }
            if (parte.getContent() instanceof Multipart interno) {
                String nombre = buscarAdjunto(interno);
                if (nombre != null) {
                    return nombre;
                }
            }
        }
        return null;
    }
}
