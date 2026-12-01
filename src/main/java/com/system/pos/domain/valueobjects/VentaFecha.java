package com.system.pos.domain.valueobjects;

import com.system.pos.domain.exception.VentaInvalidaException;
import java.time.Instant;

public record VentaFecha(Instant valor) {
    public VentaFecha {
        if (valor == null) {
            throw new VentaInvalidaException("Se requiere fecha de venta");
        }
    }
}
