package com.system.pos.application.port.out;

import com.system.pos.domain.model.Venta;

public interface RegistroVentas {
    /** Inserta la venta y todos sus detalles en una transacción. */
    void guardar(Venta venta);
}
