package com.system.pos.infrastructure.adapter.persistence.jdbc;

import com.system.pos.application.port.out.LectorVentas;
import com.system.pos.application.port.out.RegistroVentas;
import com.system.pos.application.service.dto.result.ResumenVenta;
import com.system.pos.domain.exception.DomainException;
import com.system.pos.domain.model.DetalleVenta;
import com.system.pos.domain.model.Venta;
import com.system.pos.domain.valueobjects.EstablecimientoId;
import com.system.pos.domain.valueobjects.VentaId;
import com.system.pos.infrastructure.adapter.persistence.exception.PersistenciaException;
import com.system.pos.infrastructure.adapter.persistence.mapper.FilasJdbc;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

public final class VentasJdbc implements RegistroVentas, LectorVentas {
    private final DataSource origen;

    public VentasJdbc(DataSource origen) {
        this.origen = origen;
    }

    @Override
    public void guardar(Venta venta) {
        try {
            TransaccionJdbc.ejecutar(origen, conexion -> {
                insertarVenta(conexion, venta);
                insertarDetalles(conexion, venta);
            });
        } catch (SQLException fallo) {
            throw new PersistenciaException("No se pudo guardar la venta con sus detalles", fallo);
        }
    }

    @Override
    public List<ResumenVenta> consultarHistorial(EstablecimientoId establecimiento) {
        String sql = """
                SELECT id AS venta_id, fecha, total FROM venta
                WHERE establecimiento_id = ? ORDER BY fecha DESC, id DESC
                """;
        try (var conexion = origen.getConnection();
             var consulta = conexion.prepareStatement(sql)) {
            consulta.setObject(1, establecimiento.valor());
            var historial = new ArrayList<ResumenVenta>();
            try (var filas = consulta.executeQuery()) {
                while (filas.next()) {
                    historial.add(FilasJdbc.resumen(filas));
                }
            }
            return List.copyOf(historial);
        } catch (SQLException fallo) {
            throw new PersistenciaException("No se pudo consultar el historial de ventas", fallo);
        }
    }

    @Override
    public Optional<Venta> buscar(EstablecimientoId establecimiento, VentaId venta) {
        String sql = """
                SELECT v.id AS venta_id, v.establecimiento_id, v.fecha, v.total,
                       d.id AS detalle_id, d.cantidad, d.precio_unitario, d.subtotal,
                       p.id AS producto_id, p.codigo_barras, p.nombre, p.marca, p.precio_venta
                FROM venta v
                LEFT JOIN detalle_venta d ON d.establecimiento_id = v.establecimiento_id AND d.venta_id = v.id
                LEFT JOIN producto p ON p.establecimiento_id = d.establecimiento_id AND p.id = d.producto_id
                WHERE v.establecimiento_id = ? AND v.id = ?
                ORDER BY d.orden
                """;
        try (var conexion = origen.getConnection();
             var consulta = conexion.prepareStatement(sql)) {
            consulta.setObject(1, establecimiento.valor());
            consulta.setObject(2, venta.valor());
            try (var filas = consulta.executeQuery()) {
                if (!filas.next()) {
                    return Optional.empty();
                }
                var encabezado = FilasJdbc.resumen(filas);
                var detalles = new ArrayList<DetalleVenta>();
                do {
                    detalles.add(FilasJdbc.detalle(filas));
                } while (filas.next());
                return Optional.of(FilasJdbc.venta(establecimiento, encabezado, detalles));
            }
        } catch (SQLException | DomainException fallo) {
            throw new PersistenciaException("No se pudo consultar la venta", fallo);
        }
    }

    private void insertarVenta(Connection conexion, Venta venta) throws SQLException {
        String sql = """
                INSERT INTO venta (id, establecimiento_id, fecha, total) VALUES (?, ?, ?, ?)
                """;
        try (var consulta = conexion.prepareStatement(sql)) {
            consulta.setObject(1, venta.id().valor());
            consulta.setObject(2, venta.establecimientoId().valor());
            consulta.setObject(3, venta.fecha().valor().atOffset(ZoneOffset.UTC));
            consulta.setBigDecimal(4, venta.total().valor());
            consulta.executeUpdate();
        }
    }

    private void insertarDetalles(Connection conexion, Venta venta) throws SQLException {
        String sql = """
                INSERT INTO detalle_venta
                    (id, establecimiento_id, venta_id, producto_id, orden, cantidad, precio_unitario, subtotal)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (var consulta = conexion.prepareStatement(sql)) {
            int orden = 0;
            for (var detalle : venta.detalles()) {
                consulta.setObject(1, detalle.id().valor());
                consulta.setObject(2, venta.establecimientoId().valor());
                consulta.setObject(3, venta.id().valor());
                consulta.setObject(4, detalle.producto().id().valor());
                consulta.setInt(5, orden++);
                consulta.setBigDecimal(6, detalle.cantidad().valor());
                consulta.setBigDecimal(7, detalle.precioUnitario().valor());
                consulta.setBigDecimal(8, detalle.subtotal().valor());
                consulta.addBatch();
            }
            consulta.executeBatch();
        }
    }
}
