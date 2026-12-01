# API de Envío de Correos Electrónicos (Spring Boot 4)

API REST que envía correos electrónicos **con un archivo adjunto obligatorio** a través del
servidor SMTP de Gmail, usando `JavaMailSender` y `MimeMessageHelper`. La documentación
interactiva se genera con **Springdoc OpenAPI (Swagger UI)**.

- Spring Boot 4.1.3 · Java 21 · Maven
- Springdoc OpenAPI 3.2.1

## Configuración de Gmail

1. Activa la **verificación en dos pasos** en tu cuenta de Google.
2. Ve a <https://myaccount.google.com/apppasswords> y genera una **Contraseña de aplicación**
   (16 caracteres). La contraseña normal de la cuenta no funciona para SMTP.
3. Proporciona las credenciales de una de estas dos formas (nunca en `application.properties`):

   **Opción A – variables de entorno**
   ```bash
   export MAIL_USERNAME=tu_correo@gmail.com
   export MAIL_PASSWORD=xxxxxxxxxxxxxxxx
   ```

   **Opción B – archivo local** (ignorado por Git)
   ```bash
   cp credenciales.properties.example credenciales.properties
   # edita credenciales.properties con tu correo y tu contraseña de aplicación
   ```

## Ejecución

```bash
./mvnw spring-boot:run
```

- Swagger UI: <http://localhost:8086/swagger-ui.html>
- Especificación OpenAPI (JSON): <http://localhost:8086/v3/api-docs>

## Endpoint

`POST /api/email/send` — `Content-Type: multipart/form-data`

| Campo          | Tipo    | Obligatorio | Descripción                                 |
|----------------|---------|-------------|---------------------------------------------|
| `destinatario` | texto   | Sí          | Correo del destinatario (formato válido)    |
| `asunto`       | texto   | Sí          | Asunto (máx. 200 caracteres)                |
| `cuerpo`       | texto   | Sí          | Contenido del mensaje                       |
| `esHtml`       | boolean | No          | `true` si el cuerpo es HTML (por defecto `false`) |
| `archivo`      | archivo | Sí          | Archivo adjunto (PDF, imagen, etc.), máx. 20 MB |

### Ejemplo con curl

```bash
curl -X POST http://localhost:8086/api/email/send \
  -F "destinatario=destino@gmail.com" \
  -F "asunto=Prueba de la API" \
  -F "cuerpo=Hola, te comparto el archivo adjunto." \
  -F "archivo=@reporte.pdf"
```

### Respuestas

| Código | Significado |
|--------|-------------|
| 200 | Correo enviado correctamente |
| 400 | Datos inválidos: correo mal formado, campos vacíos o archivo faltante/vacío |
| 413 | El archivo supera el tamaño máximo (20 MB) |
| 500 | Error al enviar el correo (credenciales o conexión SMTP) |

```json
{
  "estado": 200,
  "mensaje": "Correo enviado correctamente",
  "destinatario": "destino@gmail.com",
  "archivoAdjunto": "reporte.pdf",
  "fecha": "2026-12-01T10:15:30"
}
```

## Pruebas

```bash
./mvnw test
```

Las 11 pruebas usan un `JavaMailSender` simulado (Mockito), por lo que no envían correos reales
ni requieren credenciales.

## Estructura

```
src/main/java/com/ipn/mx/correos
├── config/OpenApiConfig.java              # Información general de Swagger
├── controller/EmailController.java        # Endpoint POST /api/email/send
├── dto/CorreoRequestDTO.java              # Formulario multipart validado
├── dto/RespuestaDTO.java                  # Respuesta JSON
├── exception/                             # Excepciones y manejador global (400/413/500)
└── service/                               # EmailService + implementación con MimeMessageHelper
```
