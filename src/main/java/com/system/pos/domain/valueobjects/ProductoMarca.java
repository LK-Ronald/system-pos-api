package com.system.pos.domain.valueobjects;

import com.system.pos.domain.exception.ProductoInvalidoException;

public record ProductoMarca(String valor) {
    public ProductoMarca {
        if (valor == null || valor.isBlank()) {
            throw new ProductoInvalidoException("Se requiere marca");
        }
    }
}
