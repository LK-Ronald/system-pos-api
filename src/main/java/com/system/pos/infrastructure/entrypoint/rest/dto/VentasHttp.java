package com.system.pos.infrastructure.entrypoint.rest.dto;

import com.system.pos.application.service.dto.command.RegistrarVentaComando;
import com.system.pos.application.service.dto.result.ResumenVenta;
import com.system.pos.application.service.dto.result.VentaResultado;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class VentasHttp {
    private VentasHttp() {}

    public record VentaRequest(@NotEmpty List<@Valid @NotNull LineaRequest> lineas) {
        public RegistrarVentaComando aComando() {
            return new RegistrarVentaComando(lineas.stream()
                    .map(linea -> new RegistrarVentaComando.Linea(linea.codigoBarras(), linea.cantidad()))
                    .toList());
        }
    }

    public record LineaRequest(@NotBlank String codigoBarras, @NotNull @Positive BigDecimal cantidad) {}

    public record ResumenVentaResponse(UUID id, Instant fecha, BigDecimal total) {
        public static ResumenVentaResponse de(ResumenVenta resumen) {
            return new ResumenVentaResponse(resumen.id(), resumen.fecha(), resumen.total());
        }
    }

    public record VentaResponse(UUID id, Instant fecha, BigDecimal total, List<DetalleVentaResponse> detalles) {
        public static VentaResponse de(VentaResultado venta) {
            return new VentaResponse(venta.id(), venta.fecha(), venta.total(),
                    venta.detalles().stream().map(DetalleVentaResponse::de).toList());
        }
    }

    public record DetalleVentaResponse(UUID id, UUID productoId, String codigoBarras, String nombreProducto,
                                       BigDecimal cantidad, BigDecimal precioUnitario, BigDecimal subtotal) {
        private static DetalleVentaResponse de(VentaResultado.Detalle detalle) {
            return new DetalleVentaResponse(detalle.id(), detalle.productoId(), detalle.codigoBarras(),
                    detalle.nombreProducto(), detalle.cantidad(), detalle.precioUnitario(), detalle.subtotal());
        }
    }
}
