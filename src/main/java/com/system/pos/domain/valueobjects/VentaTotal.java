package com.system.pos.domain.valueobjects;

import com.system.pos.domain.exception.VentaInvalidaException;
import java.math.BigDecimal;

public record VentaTotal(BigDecimal valor) {
    public VentaTotal {
        valor = Decimal.conUnDecimal(valor, "Importe", VentaInvalidaException::new);
        if (valor.signum() < 0) {
            throw new VentaInvalidaException("El importe debe ser mayor o igual a cero");
        }
    }
}
