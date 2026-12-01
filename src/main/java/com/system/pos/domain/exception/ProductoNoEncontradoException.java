package com.system.pos.domain.exception;

public final class ProductoNoEncontradoException extends DomainException {
    public ProductoNoEncontradoException() {
        super("No se encontró el producto en el establecimiento");
    }
}
