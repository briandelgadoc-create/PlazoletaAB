package com.plazoleta.mensajeria.infrastructure.exception;

import com.plazoleta.mensajeria.domain.exception.DatosInvalidosException;
import com.plazoleta.mensajeria.domain.exception.EnvioMensajeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ControllerAdvisor {

    @ExceptionHandler({DatosInvalidosException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<ErrorResponse> datosInvalidos(Exception e) {
        String mensaje = e instanceof DatosInvalidosException ? e.getMessage() : "El cuerpo de la solicitud no es válido";
        return build(HttpStatus.BAD_REQUEST, mensaje);
    }

    @ExceptionHandler(EnvioMensajeException.class)
    public ResponseEntity<ErrorResponse> envioFallido(EnvioMensajeException e) {
        return build(HttpStatus.BAD_GATEWAY, e.getMessage());
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String mensaje) {
        return ResponseEntity.status(status).body(new ErrorResponse(status.value(), status.getReasonPhrase(), mensaje));
    }
}
