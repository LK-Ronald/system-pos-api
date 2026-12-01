package com.system.pos.domain.valueobjects;

import com.system.pos.domain.exception.ProductoInvalidoException;

public record ProductoNombre(String valor) {
    public ProductoNombre {
        if (valor == null || valor.isBlank()) {
            throw new ProductoInvalidoException("Se requiere nombre");
        }
    }
}
