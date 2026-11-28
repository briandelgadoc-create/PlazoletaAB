package com.plazoleta.usuarios.infrastructure.exception;

import com.plazoleta.usuarios.domain.exception.CredencialesInvalidasException;
import com.plazoleta.usuarios.domain.exception.DatosInvalidosException;
import com.plazoleta.usuarios.domain.exception.RolNoEncontradoException;
import com.plazoleta.usuarios.domain.exception.UsuarioDuplicadoException;
import com.plazoleta.usuarios.domain.exception.UsuarioNoEncontradoException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ControllerAdvisor {

    @ExceptionHandler({DatosInvalidosException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<ErrorResponse> datosInvalidos(Exception e) {
        String mensaje = e instanceof DatosInvalidosException
                ? e.getMessage() : "El cuerpo de la solicitud no es válido (revisa el JSON y el formato de las fechas AAAA-MM-DD)";
        return build(HttpStatus.BAD_REQUEST, mensaje);
    }

    @ExceptionHandler({UsuarioDuplicadoException.class, DataIntegrityViolationException.class})
    public ResponseEntity<ErrorResponse> conflicto(Exception e) {
        String mensaje = e instanceof UsuarioDuplicadoException
                ? e.getMessage() : "Ya existe un usuario con ese correo o documento";
        return build(HttpStatus.CONFLICT, mensaje);
    }

    @ExceptionHandler(UsuarioNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> noEncontrado(UsuarioNoEncontradoException e) {
        return build(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<ErrorResponse> noAutenticado(CredencialesInvalidasException e) {
        return build(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    @ExceptionHandler(RolNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> rolNoEncontrado(RolNoEncontradoException e) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String mensaje) {
        return ResponseEntity.status(status).body(new ErrorResponse(status.value(), status.getReasonPhrase(), mensaje));
    }
}
