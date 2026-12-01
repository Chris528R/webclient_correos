package com.ipn.mx.correos.controller;

import com.ipn.mx.correos.exception.ArchivoInvalidoException;
import com.ipn.mx.correos.exception.CorreoException;
import com.ipn.mx.correos.service.EmailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmailController.class)
class EmailControllerTest {

    private static final String URL = "/api/email/send";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private EmailService service;

    private final MockMultipartFile pdf =
            new MockMultipartFile("archivo", "reporte.pdf", "application/pdf", "contenido".getBytes());

    @Test
    void envioExitosoRegresa200() throws Exception {
        when(service.enviarCorreoConAdjunto(eq("destino@gmail.com"), anyString(), anyString(), anyBoolean(), any()))
                .thenReturn("reporte.pdf");

        mvc.perform(multipart(URL).file(pdf)
                        .param("destinatario", "destino@gmail.com")
                        .param("asunto", "Prueba")
                        .param("cuerpo", "Hola"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value(200))
                .andExpect(jsonPath("$.archivoAdjunto").value("reporte.pdf"));
    }

    @Test
    void correoInvalidoRegresa400() throws Exception {
        mvc.perform(multipart(URL).file(pdf)
                        .param("destinatario", "no-es-correo")
                        .param("asunto", "Prueba")
                        .param("cuerpo", "Hola"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400));
        verifyNoInteractions(service);
    }

    @Test
    void sinArchivoRegresa400() throws Exception {
        mvc.perform(multipart(URL)
                        .param("destinatario", "destino@gmail.com")
                        .param("asunto", "Prueba")
                        .param("cuerpo", "Hola"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void sinAsuntoRegresa400() throws Exception {
        mvc.perform(multipart(URL).file(pdf)
                        .param("destinatario", "destino@gmail.com")
                        .param("cuerpo", "Hola"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void archivoVacioRegresa400() throws Exception {
        when(service.enviarCorreoConAdjunto(anyString(), anyString(), anyString(), anyBoolean(), any()))
                .thenThrow(new ArchivoInvalidoException("El archivo adjunto es obligatorio y no puede estar vacio"));

        mvc.perform(multipart(URL).file(pdf)
                        .param("destinatario", "destino@gmail.com")
                        .param("asunto", "Prueba")
                        .param("cuerpo", "Hola"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El archivo adjunto es obligatorio y no puede estar vacio"));
    }

    @Test
    void errorSmtpRegresa500() throws Exception {
        when(service.enviarCorreoConAdjunto(anyString(), anyString(), anyString(), anyBoolean(), any()))
                .thenThrow(new CorreoException("No fue posible enviar el correo", null));

        mvc.perform(multipart(URL).file(pdf)
                        .param("destinatario", "destino@gmail.com")
                        .param("asunto", "Prueba")
                        .param("cuerpo", "Hola"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.estado").value(500));
    }
}
