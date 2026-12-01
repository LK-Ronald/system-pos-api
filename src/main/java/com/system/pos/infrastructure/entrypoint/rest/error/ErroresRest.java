package com.system.pos.infrastructure.entrypoint.rest.error;

import com.system.pos.domain.exception.AdministradorExisteException;
import com.system.pos.domain.exception.CredencialesInvalidasException;
import com.system.pos.domain.exception.DomainException;
import com.system.pos.domain.exception.ProductoExisteException;
import com.system.pos.domain.exception.ProductoNoEncontradoException;
import com.system.pos.domain.exception.VentaNoEncontradaException;
import com.system.pos.infrastructure.adapter.persistence.exception.PersistenciaException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ErroresRest extends ResponseEntityExceptionHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(ErroresRest.class);

    @ExceptionHandler(DomainException.class)
    ProblemDetail errorDeDominio(DomainException fallo) {
        HttpStatus estado = HttpStatus.BAD_REQUEST;
        if (fallo instanceof CredencialesInvalidasException) {
            estado = HttpStatus.UNAUTHORIZED;
        } else if (fallo instanceof AdministradorExisteException || fallo instanceof ProductoExisteException) {
            estado = HttpStatus.CONFLICT;
        } else if (fallo instanceof ProductoNoEncontradoException || fallo instanceof VentaNoEncontradaException) {
            estado = HttpStatus.NOT_FOUND;
        }
        return ProblemasHttp.crear(estado, fallo.getMessage());
    }

    @ExceptionHandler(PersistenciaException.class)
    ProblemDetail errorDePersistencia(PersistenciaException fallo) {
        LOGGER.error("Error de persistencia: {}", fallo.getMessage());
        return ProblemasHttp.crear(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error al procesar la solicitud");
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception excepcion, Object cuerpo, HttpHeaders cabeceras,
                                                             HttpStatusCode estado, WebRequest solicitud) {
        if (cuerpo == null) {
            cuerpo = ProblemDetail.forStatusAndDetail(estado, estado.is5xxServerError()
                    ? "Ocurrió un error al procesar la solicitud" : "Revisa los campos y el formato de la solicitud");
        }
        return super.handleExceptionInternal(excepcion, cuerpo, cabeceras, estado, solicitud);
    }
}
