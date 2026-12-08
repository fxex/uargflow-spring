package com.uargflow.modules.perfil;

import org.springframework.http.HttpStatus;

public class PerfilException extends RuntimeException {
    private final HttpStatus status;

    public PerfilException(HttpStatus status, String mensaje) {
        super(mensaje);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
