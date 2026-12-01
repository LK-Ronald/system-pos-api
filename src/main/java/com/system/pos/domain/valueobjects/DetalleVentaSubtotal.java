package com.system.pos.domain.valueobjects;

import com.system.pos.domain.exception.DetalleVentaInvalidaException;
import java.math.BigDecimal;

public record DetalleVentaSubtotal(BigDecimal valor) {
    public DetalleVentaSubtotal {
        valor = Decimal.conUnDecimal(valor, "Importe", DetalleVentaInvalidaException::new);
        if (valor.signum() < 0) {
            throw new DetalleVentaInvalidaException("El importe debe ser mayor o igual a cero");
        }
    }
}
