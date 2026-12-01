package com.system.pos.domain.valueobjects;

import com.system.pos.domain.exception.VentaInvalidaException;
import java.util.UUID;

public record VentaId(UUID valor) {
    public VentaId {
        if (valor == null) {
            throw new VentaInvalidaException("Se requiere identificador de Venta");
        }
    }

    public static VentaId nuevo() {
        return new VentaId(UUID.randomUUID());
    }
}
