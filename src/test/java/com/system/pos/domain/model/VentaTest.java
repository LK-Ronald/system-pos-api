package com.system.pos.domain.model;

import com.system.pos.domain.exception.DetalleVentaInvalidaException;
import com.system.pos.domain.exception.ProductoDeOtroEstablecimientoException;
import com.system.pos.domain.exception.ProductoInvalidoException;
import com.system.pos.domain.exception.VentaInvalidaException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VentaTest {
    private final UUID local = UUID.randomUUID();
    private final Producto producto = Producto.registrar(local, "001", "Arroz", "Campo", new BigDecimal("10.1"));

    @Test
    void sumaSubtotalesRedondeadosYConservaPrecioHistorico() {
        var linea = DetalleVenta.de(producto, new BigDecimal("0.7"));
        var otroProducto = Producto.registrar(local, "002", "Sal", "Mar", new BigDecimal("11.0"));
        var segunda = DetalleVenta.de(otroProducto, new BigDecimal("0.1"));
        var venta = Venta.registrar(local, Instant.EPOCH, List.of(linea, segunda));
        var editado = producto.editar("Arroz integral", "Campo", BigDecimal.TEN);

        assertEquals(producto.codigoBarras(), editado.codigoBarras());
        assertEquals(new BigDecimal("0.7"), linea.cantidad().valor());
        assertEquals(new BigDecimal("7.1"), linea.subtotal().valor());
        assertEquals(new BigDecimal("8.2"), venta.total().valor());
        assertEquals(new BigDecimal("10.1"), linea.precioUnitario().valor());
        assertEquals(new BigDecimal("7.0"), DetalleVenta.de(editado, linea.cantidad().valor()).subtotal().valor());
    }

    @Test
    void recuperaUnaVentaConElPrecioAplicadoAunqueElCatalogoHayaCambiado() {
        var original = DetalleVenta.de(producto, new BigDecimal("0.7"));
        var productoActual = producto.editar("Arroz integral", "Campo", new BigDecimal("20.0"));
        var recuperado = new DetalleVenta(original.id(), productoActual, original.cantidad(),
                original.precioUnitario());
        var venta = Venta.registrar(local, Instant.EPOCH, List.of(recuperado));

        assertEquals(new BigDecimal("10.1"), recuperado.precioUnitario().valor());
        assertEquals(new BigDecimal("7.1"), recuperado.subtotal().valor());
        assertEquals(original.subtotal().valor(), venta.total().valor());
    }

    @Test
    void permiteRepetirElProductoEnDetallesDistintosYProtegeLaColeccion() {
        var primero = DetalleVenta.de(producto, BigDecimal.ONE);
        var segundo = DetalleVenta.de(producto, BigDecimal.ONE);
        var detalles = new ArrayList<>(List.of(primero, segundo));
        var venta = Venta.registrar(local, Instant.EPOCH, detalles);
        detalles.clear();

        assertEquals(List.of(primero, segundo), venta.detalles());
        assertThrows(UnsupportedOperationException.class, () -> venta.detalles().clear());
        assertThrows(VentaInvalidaException.class,
                () -> Venta.registrar(local, Instant.EPOCH, List.of(primero, primero)));
    }

    @Test
    void rechazaCantidadesYPreciosConPrecisionExcesiva() {
        var valor = new BigDecimal("0.71");
        assertThrows(DetalleVentaInvalidaException.class, () -> DetalleVenta.de(producto, valor));
        assertThrows(ProductoInvalidoException.class, () -> producto.editar("Arroz", "Campo", valor));
    }

    @Test
    void rechazaVentasVaciasOConProductosAjenos() {
        assertThrows(VentaInvalidaException.class, () -> Venta.registrar(local, Instant.EPOCH, List.of()));
        var linea = DetalleVenta.de(producto, BigDecimal.ONE);
        assertThrows(ProductoDeOtroEstablecimientoException.class,
                () -> Venta.registrar(UUID.randomUUID(), Instant.EPOCH, List.of(linea)));
    }
}
