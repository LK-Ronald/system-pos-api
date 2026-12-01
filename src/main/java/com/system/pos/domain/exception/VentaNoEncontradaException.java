package com.system.pos.domain.exception;

public final class VentaNoEncontradaException extends DomainException {
    public VentaNoEncontradaException() {
        super("No se encontró la venta en el establecimiento");
    }
}
