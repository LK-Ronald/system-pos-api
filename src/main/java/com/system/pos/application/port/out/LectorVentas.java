package com.system.pos.application.port.out;

import com.system.pos.application.service.dto.result.ResumenVenta;
import com.system.pos.domain.model.Venta;
import com.system.pos.domain.valueobjects.EstablecimientoId;
import com.system.pos.domain.valueobjects.VentaId;
import java.util.List;
import java.util.Optional;

public interface LectorVentas {
    List<ResumenVenta> consultarHistorial(EstablecimientoId establecimiento);

    /** Busca por establecimiento y UUID, reconstruyendo los detalles con los precios aplicados. */
    Optional<Venta> buscar(EstablecimientoId establecimiento, VentaId venta);
}
