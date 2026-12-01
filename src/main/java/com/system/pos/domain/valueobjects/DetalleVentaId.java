package com.system.pos.domain.valueobjects;

import com.system.pos.domain.exception.DetalleVentaInvalidaException;
import java.util.UUID;

public record DetalleVentaId(UUID valor) {
    public DetalleVentaId {
        if (valor == null) {
            throw new DetalleVentaInvalidaException("Se requiere identificador de DetalleVenta");
        }
    }

    public static DetalleVentaId nuevo() {
        return new DetalleVentaId(UUID.randomUUID());
    }
}
