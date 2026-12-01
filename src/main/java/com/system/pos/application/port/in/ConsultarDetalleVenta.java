package com.system.pos.application.port.in;

import com.system.pos.application.service.dto.EstablecimientoAutenticado;
import com.system.pos.application.service.dto.query.DetalleVentaConsulta;
import com.system.pos.application.service.dto.result.VentaResultado;

public interface ConsultarDetalleVenta {
    VentaResultado consultarDetalle(EstablecimientoAutenticado actor, DetalleVentaConsulta consulta);
}
