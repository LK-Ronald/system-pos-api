package com.system.pos.domain.valueobjects;

import com.system.pos.domain.exception.ProductoInvalidoException;
import java.math.BigDecimal;

public record ProductoPrecioVenta(BigDecimal valor) {
    public ProductoPrecioVenta {
        valor = Decimal.conUnDecimal(valor, "Precio", ProductoInvalidoException::new);
        if (valor.signum() < 0) {
            throw new ProductoInvalidoException("El precio debe ser mayor o igual a cero");
        }
    }
}
