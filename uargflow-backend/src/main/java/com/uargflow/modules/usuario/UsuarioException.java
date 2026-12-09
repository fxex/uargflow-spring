package com.uargflow.modules.usuario;

import org.springframework.http.HttpStatus;

public class UsuarioException extends RuntimeException {
    private final HttpStatus status;

    public UsuarioException(HttpStatus status, String mensaje) {
        super(mensaje);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
