package com.system.pos.application.port.in;

import com.system.pos.application.service.dto.EstablecimientoAutenticado;
import com.system.pos.application.service.dto.command.RegistrarVentaComando;
import com.system.pos.application.service.dto.result.VentaResultado;

public interface RegistrarVenta {
    /** Ejecutar este comando representa la confirmación de la venta. */
    VentaResultado registrar(EstablecimientoAutenticado actor, RegistrarVentaComando comando);
}
