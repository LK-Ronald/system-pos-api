package com.system.pos.application.service.dto.result;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record VentaResultado(UUID id, Instant fecha, BigDecimal total, List<Detalle> detalles) {
    public VentaResultado {
        detalles = List.copyOf(detalles);
    }

    public record Detalle(UUID id, UUID productoId, String codigoBarras, String nombreProducto,
                          BigDecimal cantidad, BigDecimal precioUnitario, BigDecimal subtotal) {}
}
