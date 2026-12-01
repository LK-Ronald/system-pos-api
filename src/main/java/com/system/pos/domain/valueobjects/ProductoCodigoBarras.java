package com.system.pos.domain.valueobjects;

import com.system.pos.domain.exception.ProductoInvalidoException;

public record ProductoCodigoBarras(String valor) {
    public ProductoCodigoBarras {
        if (valor == null || valor.isBlank()) {
            throw new ProductoInvalidoException("Se requiere el código de barras");
        }
    }
}
