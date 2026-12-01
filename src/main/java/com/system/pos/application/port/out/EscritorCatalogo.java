package com.system.pos.application.port.out;

import com.system.pos.domain.model.Producto;

public interface EscritorCatalogo {
    /** Inserta el producto. Lanza ProductoExisteException si el código ya existe en el establecimiento. */
    void insertar(Producto producto);

    /** Modifica nombre, marca y precio del producto identificado por su UUID y establecimiento. */
    boolean actualizar(Producto producto);
}
