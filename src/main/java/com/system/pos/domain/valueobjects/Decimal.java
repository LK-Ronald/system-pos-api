package com.system.pos.domain.valueobjects;

import com.system.pos.domain.exception.DomainException;
import java.math.BigDecimal;
import java.util.function.Function;

final class Decimal {
    private Decimal() {}

    static BigDecimal conUnDecimal(BigDecimal valor, String campo,
                                    Function<String, ? extends DomainException> error) {
        if (valor == null || valor.stripTrailingZeros().scale() > 1) {
            throw error.apply(campo + " requiere un número con hasta un decimal");
        }
        return valor.setScale(1);
    }
}
