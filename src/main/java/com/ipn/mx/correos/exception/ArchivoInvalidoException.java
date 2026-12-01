package com.ipn.mx.correos.exception;

/**
 * Se lanza cuando el archivo adjunto no se envio o esta vacio.
 */
public class ArchivoInvalidoException extends RuntimeException {

    public ArchivoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
