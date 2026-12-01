package com.system.pos.domain.valueobjects;

import com.system.pos.domain.exception.DetalleVentaInvalidaException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public record DetalleVentaPrecioUnitario(BigDecimal valor) {
    public DetalleVentaPrecioUnitario {
        valor = Decimal.conUnDecimal(valor, "Precio", DetalleVentaInvalidaException::new);
        if (valor.signum() < 0) {
            throw new DetalleVentaInvalidaException("El precio debe ser mayor o igual a cero");
        }
    }

    public DetalleVentaSubtotal subtotal(DetalleVentaCantidad cantidad) {
        if (cantidad == null) {
            throw new DetalleVentaInvalidaException("Se requiere cantidad");
        }
        return new DetalleVentaSubtotal(valor.multiply(cantidad.valor()).setScale(1, RoundingMode.CEILING));
    }
}
