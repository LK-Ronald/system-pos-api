package com.system.pos.infrastructure.adapter.persistence;

import com.system.pos.domain.exception.AdministradorExisteException;
import com.system.pos.domain.exception.ProductoExisteException;
import com.system.pos.domain.model.Administrador;
import com.system.pos.domain.model.DetalleVenta;
import com.system.pos.domain.model.Establecimiento;
import com.system.pos.domain.model.Producto;
import com.system.pos.domain.model.Venta;
import com.system.pos.domain.valueobjects.AdministradorCorreo;
import com.system.pos.domain.valueobjects.EstablecimientoDireccion;
import com.system.pos.infrastructure.adapter.persistence.exception.PersistenciaException;
import com.system.pos.infrastructure.adapter.persistence.jdbc.AdministradoresJdbc;
import com.system.pos.infrastructure.adapter.persistence.jdbc.CatalogoJdbc;
import com.system.pos.infrastructure.adapter.persistence.jdbc.VentasJdbc;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.postgresql.ds.PGSimpleDataSource;

import static org.junit.jupiter.api.Assertions.*;

/** Cada prueba inicializa y elimina un esquema aislado en la base PostgreSQL de pruebas. */
@EnabledIfEnvironmentVariable(named = "POS_TEST_DB_URL", matches = ".+")
class PersistenciaPostgresTest {
    private static final Instant FECHA = Instant.parse("2026-11-30T15:30:21.123456Z");
    private final String esquema = "pos_test_" + UUID.randomUUID().toString().replace("-", "");
    private PGSimpleDataSource origen;
    private boolean esquemaCreado;
    private AdministradoresJdbc administradores;
    private CatalogoJdbc catalogo;
    private VentasJdbc ventas;

    @BeforeEach
    void prepararEsquema() throws SQLException, IOException {
        origen = new PGSimpleDataSource();
        origen.setURL(System.getenv("POS_TEST_DB_URL"));
        if (System.getenv("POS_TEST_DB_USERNAME") != null) {
            origen.setUser(System.getenv("POS_TEST_DB_USERNAME"));
        }
        if (System.getenv("POS_TEST_DB_PASSWORD") != null) {
            origen.setPassword(System.getenv("POS_TEST_DB_PASSWORD"));
        }
        try (var conexion = origen.getConnection();
             var sentencia = conexion.createStatement()) {
            sentencia.executeUpdate("CREATE SCHEMA " + esquema);
            esquemaCreado = true;
        }
        origen.setCurrentSchema(esquema);
        try (var conexion = origen.getConnection();
             var sentencia = conexion.createStatement();
             var esquemaSql = getClass().getResourceAsStream("/database_postgres.sql")) {
            assertNotNull(esquemaSql);
            sentencia.execute(new String(esquemaSql.readAllBytes(), StandardCharsets.UTF_8));
        }
        administradores = new AdministradoresJdbc(origen);
        catalogo = new CatalogoJdbc(origen);
        ventas = new VentasJdbc(origen);
    }

    @AfterEach
    void eliminarEsquema() throws SQLException {
        if (esquemaCreado) {
            try (var conexion = origen.getConnection();
                 var sentencia = conexion.createStatement()) {
                sentencia.executeUpdate("DROP SCHEMA " + esquema + " CASCADE");
            }
        }
    }

    @Test
    void revierteElEstablecimientoSiLaCedulaEstaRepetida() throws SQLException {
        registrar("001", "original@example.com");

        assertThrows(AdministradorExisteException.class, () -> registrar("001", "nuevo@example.com"));
        assertEquals(1, contar("establecimiento"));
        assertTrue(administradores.buscarPorCorreo(new AdministradorCorreo("nuevo@example.com")).isEmpty());
    }

    @Test
    void revierteElEstablecimientoSiElCorreoEstaRepetido() throws SQLException {
        var original = registrar("001", "original@example.com");

        assertThrows(AdministradorExisteException.class, () -> registrar("002", "original@example.com"));
        assertEquals(1, contar("establecimiento"));
        assertEquals(original, administradores.buscarPorCorreo(original.correo()).orElseThrow());
    }

    @Test
    void permiteElMismoCodigoEnOtrosCatalogosYAcotaLaEdicion() {
        var local = registrar("001", "uno@example.com").establecimientoId();
        var otro = registrar("002", "dos@example.com").establecimientoId();
        var arroz = Producto.registrar(local.valor(), "001", "Arroz", "Campo", BigDecimal.TEN);
        var sal = Producto.registrar(otro.valor(), "001", "Sal", "Mar", BigDecimal.ONE);
        catalogo.insertar(arroz);
        catalogo.insertar(sal);

        assertThrows(ProductoExisteException.class, () -> catalogo.insertar(
                Producto.registrar(local.valor(), "001", "Otro", "Campo", BigDecimal.ONE)));
        var ajeno = new Producto(arroz.id(), otro, arroz.codigoBarras(), arroz.nombre(), arroz.marca(),
                arroz.precioVenta());
        assertFalse(catalogo.actualizar(ajeno));
        var editado = arroz.editar("Arroz integral", "Campo", new BigDecimal("15.5"));
        assertTrue(catalogo.actualizar(editado));
        assertEquals(editado, catalogo.buscar(local, Set.of(arroz.codigoBarras())).get(arroz.codigoBarras()));
        assertEquals(sal, catalogo.buscar(otro, Set.of(sal.codigoBarras())).get(sal.codigoBarras()));
    }

    @Test
    void recuperaUnaVentaConImportesHistoricosYRestringeElAccesoPorEstablecimiento() {
        var local = registrar("001", "uno@example.com").establecimientoId();
        var otro = registrar("002", "dos@example.com").establecimientoId();
        var arroz = Producto.registrar(local.valor(), "001", "Arroz", "Campo", new BigDecimal("10.1"));
        var sal = Producto.registrar(local.valor(), "002", "Sal", "Mar", BigDecimal.TEN);
        catalogo.insertar(arroz);
        catalogo.insertar(sal);
        var primera = DetalleVenta.de(arroz, new BigDecimal("0.7"));
        var segunda = DetalleVenta.de(sal, new BigDecimal("0.7"));
        var venta = Venta.registrar(local.valor(), FECHA, List.of(primera, segunda));
        ventas.guardar(venta);
        catalogo.actualizar(arroz.editar("Arroz integral", "Campo", new BigDecimal("20")));

        var recuperada = ventas.buscar(local, venta.id()).orElseThrow();
        assertEquals(FECHA, recuperada.fecha().valor());
        assertEquals(List.of(primera.id(), segunda.id()), recuperada.detalles().stream().map(DetalleVenta::id).toList());
        assertEquals(new BigDecimal("0.7"), recuperada.detalles().get(0).cantidad().valor());
        assertEquals(new BigDecimal("10.1"), recuperada.detalles().get(0).precioUnitario().valor());
        assertEquals(new BigDecimal("7.1"), recuperada.detalles().get(0).subtotal().valor());
        assertEquals(new BigDecimal("7.0"), recuperada.detalles().get(1).subtotal().valor());
        assertEquals(new BigDecimal("14.1"), recuperada.total().valor());
        assertEquals(venta.id().valor(), ventas.consultarHistorial(local).get(0).id());
        assertTrue(ventas.consultarHistorial(otro).isEmpty());
        assertTrue(ventas.buscar(otro, venta.id()).isEmpty());
    }

    @Test
    void revierteLaVentaCompletaSiUnDetalleReferenciaUnProductoDeOtroEstablecimiento() throws SQLException {
        var local = registrar("001", "uno@example.com").establecimientoId();
        var otro = registrar("002", "dos@example.com").establecimientoId();
        var propio = Producto.registrar(local.valor(), "001", "Arroz", "Campo", BigDecimal.TEN);
        var ajeno = Producto.registrar(otro.valor(), "002", "Sal", "Mar", BigDecimal.ONE);
        catalogo.insertar(propio);
        catalogo.insertar(ajeno);
        var referenciaInvalida = new Producto(ajeno.id(), local, ajeno.codigoBarras(), ajeno.nombre(), ajeno.marca(),
                ajeno.precioVenta());
        var venta = Venta.registrar(local.valor(), FECHA, List.of(
                DetalleVenta.de(propio, BigDecimal.ONE), DetalleVenta.de(referenciaInvalida, BigDecimal.ONE)));

        assertThrows(PersistenciaException.class, () -> ventas.guardar(venta));
        assertTrue(ventas.buscar(local, venta.id()).isEmpty());
        assertEquals(0, contar("detalle_venta"));
    }

    private Administrador registrar(String cedula, String correo) {
        var establecimiento = Establecimiento.registrar("Tienda", new EstablecimientoDireccion("Calle 1", null, null));
        var administrador = new Administrador(cedula, correo, "hash-simulado", establecimiento.id().valor());
        administradores.registrar(administrador, establecimiento);
        return administrador;
    }

    private long contar(String tabla) throws SQLException {
        try (var conexion = origen.getConnection();
             var sentencia = conexion.createStatement();
             var filas = sentencia.executeQuery("SELECT count(*) FROM " + tabla)) {
            filas.next();
            return filas.getLong(1);
        }
    }
}
