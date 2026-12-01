package com.system.pos.application.service.dto.command;

import com.system.pos.domain.exception.VentaInvalidaException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public record RegistrarVentaComando(List<Linea> lineas) {
    public RegistrarVentaComando {
        if (lineas == null || lineas.isEmpty() || lineas.stream().anyMatch(Objects::isNull)) {
            throw new VentaInvalidaException("La venta requiere al menos un detalle válido");
        }
        lineas = List.copyOf(lineas);
    }

    public record Linea(String codigoBarras, BigDecimal cantidad) {}
}
