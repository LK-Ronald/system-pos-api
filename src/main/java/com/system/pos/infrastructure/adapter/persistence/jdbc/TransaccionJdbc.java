package com.system.pos.infrastructure.adapter.persistence.jdbc;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;

final class TransaccionJdbc {
    private TransaccionJdbc() {}

    static void ejecutar(DataSource origen, Operacion operacion) throws SQLException {
        try (var conexion = origen.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                operacion.ejecutar(conexion);
                conexion.commit();
            } catch (SQLException | RuntimeException fallo) {
                try {
                    conexion.rollback();
                } catch (SQLException falloRollback) {
                    fallo.addSuppressed(falloRollback);
                }
                throw fallo;
            }
        }
    }

    @FunctionalInterface
    interface Operacion {
        void ejecutar(Connection conexion) throws SQLException;
    }
}
