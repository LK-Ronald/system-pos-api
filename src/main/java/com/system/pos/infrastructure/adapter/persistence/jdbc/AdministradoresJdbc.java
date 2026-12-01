package com.system.pos.infrastructure.adapter.persistence.jdbc;

import com.system.pos.application.port.out.Administradores;
import com.system.pos.domain.exception.AdministradorExisteException;
import com.system.pos.domain.exception.AdministradorInvalidoException;
import com.system.pos.domain.exception.DomainException;
import com.system.pos.domain.model.Administrador;
import com.system.pos.domain.model.Establecimiento;
import com.system.pos.domain.valueobjects.AdministradorCorreo;
import com.system.pos.infrastructure.adapter.persistence.exception.PersistenciaException;
import com.system.pos.infrastructure.adapter.persistence.mapper.FilasJdbc;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;
import javax.sql.DataSource;

public final class AdministradoresJdbc implements Administradores {
    private final DataSource origen;

    public AdministradoresJdbc(DataSource origen) {
        this.origen = origen;
    }

    @Override
    public void registrar(Administrador administrador, Establecimiento establecimiento) {
        if (!administrador.establecimientoId().equals(establecimiento.id())) {
            throw new AdministradorInvalidoException("El administrador debe pertenecer al establecimiento registrado");
        }
        try {
            TransaccionJdbc.ejecutar(origen, conexion -> {
                insertarEstablecimiento(conexion, establecimiento);
                insertarAdministrador(conexion, administrador);
            });
        } catch (SQLException fallo) {
            throw new PersistenciaException("No se pudo registrar el administrador y su establecimiento", fallo);
        }
    }

    @Override
    public Optional<Administrador> buscarPorCorreo(AdministradorCorreo correo) {
        String sql = """
                SELECT cedula, correo, hash_contrasena, establecimiento_id
                FROM administrador WHERE correo = ?
                """;
        try (var conexion = origen.getConnection();
             var consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, correo.valor());
            try (var filas = consulta.executeQuery()) {
                return filas.next() ? Optional.of(FilasJdbc.administrador(filas)) : Optional.empty();
            }
        } catch (SQLException | DomainException fallo) {
            throw new PersistenciaException("No se pudo consultar el administrador", fallo);
        }
    }

    private void insertarEstablecimiento(Connection conexion, Establecimiento establecimiento) throws SQLException {
        String sql = """
                INSERT INTO establecimiento (id, nombre, calle, manzana, lote) VALUES (?, ?, ?, ?, ?)
                """;
        try (var consulta = conexion.prepareStatement(sql)) {
            consulta.setObject(1, establecimiento.id().valor());
            consulta.setString(2, establecimiento.nombre().valor());
            consulta.setString(3, establecimiento.direccion().calle());
            consulta.setString(4, establecimiento.direccion().manzana());
            consulta.setString(5, establecimiento.direccion().lote());
            consulta.executeUpdate();
        }
    }

    private void insertarAdministrador(Connection conexion, Administrador administrador) throws SQLException {
        String sql = """
                INSERT INTO administrador (cedula, correo, hash_contrasena, establecimiento_id)
                VALUES (?, ?, ?, ?) ON CONFLICT DO NOTHING
                """;
        try (var consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, administrador.cedula().valor());
            consulta.setString(2, administrador.correo().valor());
            consulta.setString(3, administrador.hashContrasena().valor());
            consulta.setObject(4, administrador.establecimientoId().valor());
            if (consulta.executeUpdate() == 0) {
                throw new AdministradorExisteException();
            }
        }
    }
}
