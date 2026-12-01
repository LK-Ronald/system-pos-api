package com.system.pos.application.port.in;

import com.system.pos.application.service.dto.EstablecimientoAutenticado;
import com.system.pos.application.service.dto.command.EditarProductoComando;
import com.system.pos.application.service.dto.result.ProductoResultado;

public interface EditarProducto {
    ProductoResultado editar(EstablecimientoAutenticado actor, EditarProductoComando comando);
}
