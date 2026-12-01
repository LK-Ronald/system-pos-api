package com.system.pos.application.port.out;

import com.system.pos.domain.model.Producto;
import com.system.pos.domain.valueobjects.EstablecimientoId;
import com.system.pos.domain.valueobjects.ProductoCodigoBarras;
import java.util.Map;
import java.util.Set;

public interface LectorCatalogo {
    /** Devuelve los productos encontrados en el establecimiento, indexados por código. */
    Map<ProductoCodigoBarras, Producto> buscar(EstablecimientoId establecimiento, Set<ProductoCodigoBarras> codigos);
}
