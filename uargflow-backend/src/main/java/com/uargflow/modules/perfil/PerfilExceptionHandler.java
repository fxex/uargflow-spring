package com.uargflow.modules.perfil;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = {PerfilController.class, PermisoController.class})
public class PerfilExceptionHandler {
    @ExceptionHandler(PerfilException.class)
    public ResponseEntity<ProblemDetail> manejarPerfil(PerfilException exception) {
        return problema(exception.getStatus(), exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> manejarValidacion(MethodArgumentNotValidException exception) {
        return problema(HttpStatus.BAD_REQUEST, "Datos de perfil inválidos");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> manejarJson(HttpMessageNotReadableException exception) {
        return problema(HttpStatus.BAD_REQUEST, "JSON inválido");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> manejarIntegridad(DataIntegrityViolationException exception) {
        return problema(HttpStatus.CONFLICT, "Conflicto de integridad al guardar el perfil");
    }

    private ResponseEntity<ProblemDetail> problema(HttpStatusCode status, String mensaje) {
        return ResponseEntity.status(status).body(ProblemDetail.forStatusAndDetail(status, mensaje));
    }
}
