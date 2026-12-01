package com.system.pos.application.port.in;

import com.system.pos.application.service.dto.EstablecimientoAutenticado;
import com.system.pos.application.service.dto.query.BuscarProductoConsulta;
import com.system.pos.application.service.dto.result.ProductoResultado;

public interface BuscarProducto {
    ProductoResultado buscar(EstablecimientoAutenticado actor, BuscarProductoConsulta consulta);
}
