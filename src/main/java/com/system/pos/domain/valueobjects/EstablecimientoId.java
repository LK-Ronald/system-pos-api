package com.system.pos.domain.valueobjects;

import com.system.pos.domain.exception.EstablecimientoInvalidoException;
import java.util.UUID;

public record EstablecimientoId(UUID valor) {
    public EstablecimientoId {
        if (valor == null) {
            throw new EstablecimientoInvalidoException("Se requiere identificador de Establecimiento");
        }
    }

    public static EstablecimientoId nuevo() {
        return new EstablecimientoId(UUID.randomUUID());
    }
}
