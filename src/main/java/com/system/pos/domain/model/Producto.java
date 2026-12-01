package com.system.pos.domain.model;

import com.system.pos.domain.exception.ProductoInvalidoException;
import com.system.pos.domain.valueobjects.ProductoCodigoBarras;
import com.system.pos.domain.valueobjects.ProductoPrecioVenta;

import com.system.pos.domain.valueobjects.EstablecimientoId;
import com.system.pos.domain.valueobjects.ProductoId;
import com.system.pos.domain.valueobjects.ProductoNombre;
import com.system.pos.domain.valueobjects.ProductoMarca;
import java.math.BigDecimal;
import java.util.UUID;

public record Producto(ProductoId id, EstablecimientoId establecimientoId, ProductoCodigoBarras codigoBarras, ProductoNombre nombre,
                       ProductoMarca marca, ProductoPrecioVenta precioVenta) {
    public Producto {
        if (id == null) {
            throw new ProductoInvalidoException("Se requiere id");
        }
        if (establecimientoId == null) {
            throw new ProductoInvalidoException("Se requiere establecimientoId");
        }
        if (codigoBarras == null) {
            throw new ProductoInvalidoException("Se requiere código de barras");
        }
        if (nombre == null) {
            throw new ProductoInvalidoException("Se requiere nombre");
        }
        if (marca == null) {
            throw new ProductoInvalidoException("Se requiere marca");
        }
        if (precioVenta == null) {
            throw new ProductoInvalidoException("Se requiere precioVenta");
        }
    }

    public static Producto registrar(UUID establecimientoId, String codigoBarras, String nombre,
                                     String marca, BigDecimal precioVenta) {
        return new Producto(ProductoId.nuevo(), new EstablecimientoId(establecimientoId),
                new ProductoCodigoBarras(codigoBarras), new ProductoNombre(nombre), new ProductoMarca(marca), new ProductoPrecioVenta(precioVenta));
    }

    public Producto editar(String nombre, String marca, BigDecimal precioVenta) {
        return new Producto(id, establecimientoId, codigoBarras, new ProductoNombre(nombre), new ProductoMarca(marca), new ProductoPrecioVenta(precioVenta));
    }
}
