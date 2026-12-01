package com.system.pos.application.port.in;

import com.system.pos.application.service.dto.EstablecimientoAutenticado;
import com.system.pos.application.service.dto.command.RegistrarProductoComando;
import com.system.pos.application.service.dto.result.ProductoResultado;

public interface RegistrarProducto {
    ProductoResultado registrar(EstablecimientoAutenticado actor, RegistrarProductoComando comando);
}
