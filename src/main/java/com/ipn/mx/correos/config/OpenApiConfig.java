package com.ipn.mx.correos.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuracion general de la documentacion OpenAPI 3 que muestra Swagger UI.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiCorreos(@Value("${server.port:8080}") String puerto) {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Envio de Correos Electronicos")
                        .version("1.0.0")
                        .description("""
                                API REST desarrollada con Spring Boot 4 que envia correos electronicos \
                                con un archivo adjunto a traves del servidor SMTP de Gmail, \
                                utilizando JavaMailSender y MimeMessageHelper.""")
                        .contact(new Contact()
                                .name("Christopher Rodriguez Mendoza - ESCOM IPN"))
                        .license(new License().name("Uso academico")))
                .servers(List.of(new Server()
                        .url("http://localhost:" + puerto)
                        .description("Servidor local de desarrollo")));
    }
}
