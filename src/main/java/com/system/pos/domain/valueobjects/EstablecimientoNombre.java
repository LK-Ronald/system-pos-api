package com.system.pos.domain.valueobjects;

import com.system.pos.domain.exception.EstablecimientoInvalidoException;

public record EstablecimientoNombre(String valor) {
    public EstablecimientoNombre {
        if (valor == null || valor.isBlank()) {
            throw new EstablecimientoInvalidoException("Se requiere nombre");
        }
    }
}
