package com.system.pos.application.service.dto;

import com.system.pos.domain.valueobjects.EstablecimientoId;
import java.util.Objects;

/** El punto de entrada lo construye a partir de una identidad autenticada. */
public record EstablecimientoAutenticado(EstablecimientoId id) {
    public EstablecimientoAutenticado {
        Objects.requireNonNull(id, "Se requiere un establecimiento autenticado");
    }
}
