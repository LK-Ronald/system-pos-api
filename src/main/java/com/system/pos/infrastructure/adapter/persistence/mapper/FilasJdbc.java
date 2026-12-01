package com.system.pos.infrastructure.adapter.persistence.mapper;

import com.system.pos.application.service.dto.result.ResumenVenta;
import com.system.pos.domain.model.Administrador;
import com.system.pos.domain.model.DetalleVenta;
import com.system.pos.domain.model.Producto;
import com.system.pos.domain.model.Venta;
import com.system.pos.domain.valueobjects.DetalleVentaCantidad;
import com.system.pos.domain.valueobjects.DetalleVentaId;
import com.system.pos.domain.valueobjects.DetalleVentaPrecioUnitario;
import com.system.pos.domain.valueobjects.EstablecimientoId;
import com.system.pos.domain.valueobjects.ProductoCodigoBarras;
import com.system.pos.domain.valueobjects.ProductoId;
import com.system.pos.domain.valueobjects.ProductoMarca;
import com.system.pos.domain.valueobjects.ProductoNombre;
import com.system.pos.domain.valueobjects.ProductoPrecioVenta;
import com.system.pos.domain.valueobjects.VentaFecha;
import com.system.pos.domain.valueobjects.VentaId;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class FilasJdbc {
    private FilasJdbc() {}

    public static Administrador administrador(ResultSet fila) throws SQLException {
        return new Administrador(fila.getString("cedula"), fila.getString("correo"),
                fila.getString("hash_contrasena"), fila.getObject("establecimiento_id", UUID.class));
    }

    public static Producto producto(ResultSet fila) throws SQLException {
        return new Producto(new ProductoId(fila.getObject("producto_id", UUID.class)),
                new EstablecimientoId(fila.getObject("establecimiento_id", UUID.class)),
                new ProductoCodigoBarras(fila.getString("codigo_barras")), new ProductoNombre(fila.getString("nombre")),
                new ProductoMarca(fila.getString("marca")), new ProductoPrecioVenta(fila.getBigDecimal("precio_venta")));
    }

    public static ResumenVenta resumen(ResultSet fila) throws SQLException {
        return new ResumenVenta(fila.getObject("venta_id", UUID.class),
                fila.getObject("fecha", OffsetDateTime.class).toInstant(), fila.getBigDecimal("total"));
    }

    public static DetalleVenta detalle(ResultSet fila) throws SQLException {
        var id = fila.getObject("detalle_id", UUID.class);
        if (id == null) {
            throw new SQLException("La venta almacenada no tiene detalles");
        }
        var detalle = new DetalleVenta(new DetalleVentaId(id), producto(fila),
                new DetalleVentaCantidad(fila.getBigDecimal("cantidad")),
                new DetalleVentaPrecioUnitario(fila.getBigDecimal("precio_unitario")));
        if (detalle.subtotal().valor().compareTo(fila.getBigDecimal("subtotal")) != 0) {
            throw new SQLException("El subtotal almacenado no coincide con el detalle de venta");
        }
        return detalle;
    }

    public static Venta venta(EstablecimientoId establecimiento, ResumenVenta encabezado,
                              List<DetalleVenta> detalles) throws SQLException {
        var venta = new Venta(new VentaId(encabezado.id()), establecimiento, new VentaFecha(encabezado.fecha()), detalles);
        if (venta.total().valor().compareTo(encabezado.total()) != 0) {
            throw new SQLException("El total almacenado no coincide con los detalles de venta");
        }
        return venta;
    }
}
