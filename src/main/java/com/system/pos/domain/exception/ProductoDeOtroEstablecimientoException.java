package com.system.pos.domain.exception;

public final class ProductoDeOtroEstablecimientoException extends DomainException {
    public ProductoDeOtroEstablecimientoException() {
        super("El producto pertenece a otro establecimiento.");
    }
}
