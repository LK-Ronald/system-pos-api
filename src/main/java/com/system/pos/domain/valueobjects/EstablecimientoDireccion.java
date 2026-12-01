package com.system.pos.domain.valueobjects;

import com.system.pos.domain.exception.EstablecimientoInvalidoException;

public record EstablecimientoDireccion(String calle, String manzana, String lote) {
    public EstablecimientoDireccion {
        if (java.util.stream.Stream.of(calle, manzana, lote)
                .allMatch(parte -> parte == null || parte.isBlank())) {
            throw new EstablecimientoInvalidoException("Se requiere una dirección");
        }
    }
}
