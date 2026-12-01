package com.system.pos.domain.valueobjects;

import com.system.pos.domain.exception.DetalleVentaInvalidaException;
import java.math.BigDecimal;

public record DetalleVentaCantidad(BigDecimal valor) {
    public DetalleVentaCantidad {
        valor = Decimal.conUnDecimal(valor, "Cantidad", DetalleVentaInvalidaException::new);
        if (valor.signum() <= 0) {
            throw new DetalleVentaInvalidaException("La cantidad debe ser positiva");
        }
    }
}
