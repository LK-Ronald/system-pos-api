package com.system.pos.domain.model;

import com.system.pos.domain.exception.DetalleVentaInvalidaException;
import com.system.pos.domain.valueobjects.DetalleVentaCantidad;
import com.system.pos.domain.valueobjects.DetalleVentaId;
import com.system.pos.domain.valueobjects.DetalleVentaPrecioUnitario;
import com.system.pos.domain.valueobjects.DetalleVentaSubtotal;
import java.math.BigDecimal;

public record DetalleVenta(DetalleVentaId id, Producto producto, DetalleVentaCantidad cantidad,
                           DetalleVentaPrecioUnitario precioUnitario) {
    public DetalleVenta {
        if (id == null) {
            throw new DetalleVentaInvalidaException("Se requiere id");
        }
        if (producto == null) {
            throw new DetalleVentaInvalidaException("Se requiere producto");
        }
        if (cantidad == null) {
            throw new DetalleVentaInvalidaException("Se requiere cantidad");
        }
        if (precioUnitario == null) {
            throw new DetalleVentaInvalidaException("Se requiere precio unitario");
        }
    }

    public DetalleVenta(DetalleVentaId id, Producto producto, DetalleVentaCantidad cantidad) {
        this(id, producto, cantidad, precioDeCatalogo(producto));
    }

    public static DetalleVenta de(Producto producto, BigDecimal cantidad) {
        return new DetalleVenta(DetalleVentaId.nuevo(), producto, new DetalleVentaCantidad(cantidad));
    }

    private static DetalleVentaPrecioUnitario precioDeCatalogo(Producto producto) {
        if (producto == null) {
            throw new DetalleVentaInvalidaException("Se requiere producto");
        }
        return new DetalleVentaPrecioUnitario(producto.precioVenta().valor());
    }

    public DetalleVentaSubtotal subtotal() {
        return precioUnitario.subtotal(cantidad);
    }
}
