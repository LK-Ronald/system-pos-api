package com.system.pos.domain.model;

import com.system.pos.domain.exception.ProductoDeOtroEstablecimientoException;
import com.system.pos.domain.exception.VentaInvalidaException;
import com.system.pos.domain.valueobjects.DetalleVentaId;
import com.system.pos.domain.valueobjects.EstablecimientoId;
import com.system.pos.domain.valueobjects.VentaFecha;
import com.system.pos.domain.valueobjects.VentaId;
import com.system.pos.domain.valueobjects.VentaTotal;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record Venta(VentaId id, EstablecimientoId establecimientoId, VentaFecha fecha, List<DetalleVenta> detalles) {
    public Venta {
        if (id == null) {
            throw new VentaInvalidaException("Se requiere id");
        }
        if (establecimientoId == null) {
            throw new VentaInvalidaException("Se requiere establecimientoId");
        }
        if (fecha == null) {
            throw new VentaInvalidaException("Se requiere fecha");
        }
        if (detalles == null || detalles.stream().anyMatch(Objects::isNull)) {
            throw new VentaInvalidaException("Se requieren detalles válidos");
        }
        detalles = List.copyOf(detalles);
        if (detalles.isEmpty()) {
            throw new VentaInvalidaException("La venta requiere al menos un producto");
        }
        var identificadores = new HashSet<DetalleVentaId>();
        for (DetalleVenta detalle : detalles) {
            if (!establecimientoId.equals(detalle.producto().establecimientoId())) {
                throw new ProductoDeOtroEstablecimientoException();
            }
            if (!identificadores.add(detalle.id())) {
                throw new VentaInvalidaException("La venta contiene un identificador de detalle repetido");
            }
        }
    }

    public static Venta registrar(UUID establecimientoId, Instant fecha, List<DetalleVenta> detalles) {
        return new Venta(VentaId.nuevo(), new EstablecimientoId(establecimientoId), new VentaFecha(fecha), detalles);
    }

    public VentaTotal total() {
        BigDecimal suma = detalles.stream()
                .map(detalle -> detalle.subtotal().valor())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new VentaTotal(suma);
    }
}
