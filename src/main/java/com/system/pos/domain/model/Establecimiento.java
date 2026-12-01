package com.system.pos.domain.model;

import com.system.pos.domain.exception.EstablecimientoInvalidoException;
import com.system.pos.domain.valueobjects.EstablecimientoDireccion;

import com.system.pos.domain.valueobjects.EstablecimientoId;
import com.system.pos.domain.valueobjects.EstablecimientoNombre;

public record Establecimiento(EstablecimientoId id, EstablecimientoNombre nombre, EstablecimientoDireccion direccion) {
    public Establecimiento {
        if (id == null) {
            throw new EstablecimientoInvalidoException("Se requiere id");
        }
        if (nombre == null) {
            throw new EstablecimientoInvalidoException("Se requiere nombre");
        }
        if (direccion == null) {
            throw new EstablecimientoInvalidoException("Se requiere dirección");
        }
    }

    public static Establecimiento registrar(String nombre, EstablecimientoDireccion direccion) {
        return new Establecimiento(EstablecimientoId.nuevo(), new EstablecimientoNombre(nombre), direccion);
    }
}
