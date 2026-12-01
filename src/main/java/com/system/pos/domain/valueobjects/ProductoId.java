package com.system.pos.domain.valueobjects;

import com.system.pos.domain.exception.ProductoInvalidoException;
import java.util.UUID;

public record ProductoId(UUID valor) {
    public ProductoId {
        if (valor == null) {
            throw new ProductoInvalidoException("Se requiere identificador de Producto");
        }
    }

    public static ProductoId nuevo() {
        return new ProductoId(UUID.randomUUID());
    }
}
