package com.system.pos.infrastructure.entrypoint.rest.error;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;

public final class ProblemasHttp {
    private ProblemasHttp() {}

    public static ProblemDetail crear(HttpStatus estado, String detalle) {
        return ProblemDetail.forStatusAndDetail(estado, detalle);
    }

    public static void escribir(ObjectMapper json, HttpServletResponse respuesta, HttpStatus estado, String detalle)
            throws IOException {
        respuesta.setStatus(estado.value());
        respuesta.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        json.writeValue(respuesta.getOutputStream(), crear(estado, detalle));
    }
}
