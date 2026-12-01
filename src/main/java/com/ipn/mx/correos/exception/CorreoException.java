package com.ipn.mx.correos.exception;

/**
 * Se lanza cuando el correo no pudo construirse o enviarse.
 */
public class CorreoException extends RuntimeException {

    public CorreoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
