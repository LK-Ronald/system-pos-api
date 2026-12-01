package com.system.pos.domain.exception;

public final class ProductoExisteException extends DomainException {
    public ProductoExisteException() {
        super("Ya existe un producto con ese código de barras en el establecimiento");
    }
}
