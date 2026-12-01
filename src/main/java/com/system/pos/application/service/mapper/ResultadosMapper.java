package com.system.pos.application.service.mapper;

import com.system.pos.application.service.dto.result.ProductoResultado;
import com.system.pos.application.service.dto.result.RegistroAdministrador;
import com.system.pos.application.service.dto.result.VentaResultado;
import com.system.pos.domain.model.Administrador;
import com.system.pos.domain.model.DetalleVenta;
import com.system.pos.domain.model.Producto;
import com.system.pos.domain.model.Venta;

public final class ResultadosMapper {
    private ResultadosMapper() {}

    public static RegistroAdministrador de(Administrador administrador) {
        return new RegistroAdministrador(administrador.cedula().valor(), administrador.correo().valor(),
                administrador.establecimientoId().valor());
    }

    public static ProductoResultado de(Producto producto) {
        return new ProductoResultado(producto.id().valor(), producto.codigoBarras().valor(),
                producto.nombre().valor(), producto.marca().valor(), producto.precioVenta().valor());
    }

    public static VentaResultado de(Venta venta) {
        return new VentaResultado(venta.id().valor(), venta.fecha().valor(), venta.total().valor(),
                venta.detalles().stream().map(ResultadosMapper::de).toList());
    }

    private static VentaResultado.Detalle de(DetalleVenta detalle) {
        var producto = detalle.producto();
        return new VentaResultado.Detalle(detalle.id().valor(), producto.id().valor(),
                producto.codigoBarras().valor(), producto.nombre().valor(), detalle.cantidad().valor(),
                detalle.precioUnitario().valor(), detalle.subtotal().valor());
    }
}
