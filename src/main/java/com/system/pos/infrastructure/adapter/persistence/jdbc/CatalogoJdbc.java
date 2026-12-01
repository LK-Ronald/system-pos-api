package com.system.pos.infrastructure.adapter.persistence.jdbc;

import com.system.pos.application.port.out.EscritorCatalogo;
import com.system.pos.application.port.out.LectorCatalogo;
import com.system.pos.domain.exception.DomainException;
import com.system.pos.domain.exception.ProductoExisteException;
import com.system.pos.domain.model.Producto;
import com.system.pos.domain.valueobjects.EstablecimientoId;
import com.system.pos.domain.valueobjects.ProductoCodigoBarras;
import com.system.pos.infrastructure.adapter.persistence.exception.PersistenciaException;
import com.system.pos.infrastructure.adapter.persistence.mapper.FilasJdbc;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import javax.sql.DataSource;

public final class CatalogoJdbc implements LectorCatalogo, EscritorCatalogo {
    private final DataSource origen;

    public CatalogoJdbc(DataSource origen) {
        this.origen = origen;
    }

    @Override
    public Map<ProductoCodigoBarras, Producto> buscar(EstablecimientoId establecimiento,
                                                     Set<ProductoCodigoBarras> codigos) {
        if (codigos.isEmpty()) {
            return Map.of();
        }
        String sql = """
                SELECT id AS producto_id, establecimiento_id, codigo_barras, nombre, marca, precio_venta
                FROM producto WHERE establecimiento_id = ? AND codigo_barras = ANY (?)
                """;
        try (var conexion = origen.getConnection();
             var consulta = conexion.prepareStatement(sql)) {
            var valores = codigos.stream().map(ProductoCodigoBarras::valor).toArray(String[]::new);
            var arregloSql = conexion.createArrayOf("text", valores);
            try {
                consulta.setObject(1, establecimiento.valor());
                consulta.setArray(2, arregloSql);
                var productos = new HashMap<ProductoCodigoBarras, Producto>();
                try (var filas = consulta.executeQuery()) {
                    while (filas.next()) {
                        var producto = FilasJdbc.producto(filas);
                        productos.put(producto.codigoBarras(), producto);
                    }
                }
                return Map.copyOf(productos);
            } finally {
                arregloSql.free();
            }
        } catch (SQLException | DomainException fallo) {
            throw new PersistenciaException("No se pudo consultar el catálogo", fallo);
        }
    }

    @Override
    public void insertar(Producto producto) {
        String sql = """
                INSERT INTO producto (id, establecimiento_id, codigo_barras, nombre, marca, precio_venta)
                VALUES (?, ?, ?, ?, ?, ?) ON CONFLICT (establecimiento_id, codigo_barras) DO NOTHING
                """;
        try (var conexion = origen.getConnection();
             var consulta = conexion.prepareStatement(sql)) {
            consulta.setObject(1, producto.id().valor());
            consulta.setObject(2, producto.establecimientoId().valor());
            consulta.setString(3, producto.codigoBarras().valor());
            consulta.setString(4, producto.nombre().valor());
            consulta.setString(5, producto.marca().valor());
            consulta.setBigDecimal(6, producto.precioVenta().valor());
            if (consulta.executeUpdate() == 0) {
                throw new ProductoExisteException();
            }
        } catch (SQLException fallo) {
            throw new PersistenciaException("No se pudo registrar el producto", fallo);
        }
    }

    @Override
    public boolean actualizar(Producto producto) {
        String sql = """
                UPDATE producto SET nombre = ?, marca = ?, precio_venta = ?
                WHERE establecimiento_id = ? AND id = ?
                """;
        try (var conexion = origen.getConnection();
             var consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, producto.nombre().valor());
            consulta.setString(2, producto.marca().valor());
            consulta.setBigDecimal(3, producto.precioVenta().valor());
            consulta.setObject(4, producto.establecimientoId().valor());
            consulta.setObject(5, producto.id().valor());
            return consulta.executeUpdate() == 1;
        } catch (SQLException fallo) {
            throw new PersistenciaException("No se pudo actualizar el producto", fallo);
        }
    }
}
