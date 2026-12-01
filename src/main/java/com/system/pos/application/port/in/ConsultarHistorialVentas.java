package com.system.pos.application.port.in;

import com.system.pos.application.service.dto.EstablecimientoAutenticado;
import com.system.pos.application.service.dto.result.ResumenVenta;
import java.util.List;

public interface ConsultarHistorialVentas {
    List<ResumenVenta> consultarHistorial(EstablecimientoAutenticado actor);
}
