package com.system.pos.domain.valueobjects;

import com.system.pos.domain.exception.AdministradorInvalidoException;
import com.system.pos.domain.exception.DetalleVentaInvalidaException;
import com.system.pos.domain.exception.EstablecimientoInvalidoException;
import com.system.pos.domain.exception.ProductoInvalidoException;
import com.system.pos.domain.exception.VentaInvalidaException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValoresTest {
    @Test
    void validaLosAtributosDeLosModelos() {
        assertThrows(ProductoInvalidoException.class, () -> new ProductoNombre("  "));
        assertThrows(ProductoInvalidoException.class, () -> new ProductoMarca(null));
        assertThrows(AdministradorInvalidoException.class, () -> new AdministradorHashContrasena(""));
        assertThrows(VentaInvalidaException.class, () -> new VentaFecha(null));
        assertThrows(DetalleVentaInvalidaException.class, () -> new DetalleVentaSubtotal(new BigDecimal("-0.1")));
        assertThrows(EstablecimientoInvalidoException.class, () -> new EstablecimientoId(null));
        assertThrows(ProductoInvalidoException.class, () -> new ProductoId(null));
        assertThrows(VentaInvalidaException.class, () -> new VentaId(null));
        assertThrows(DetalleVentaInvalidaException.class, () -> new DetalleVentaId(null));
    }

    @Test
    void validaIdentificadoresSinPerderCerosIniciales() {
        assertEquals("001", new AdministradorCedula("001").valor());
        assertEquals("001A", new ProductoCodigoBarras("001A").valor());
        assertThrows(AdministradorInvalidoException.class, () -> new AdministradorCedula("A1"));
        assertThrows(AdministradorInvalidoException.class, () -> new AdministradorCorreo("a@@b"));
        assertThrows(ProductoInvalidoException.class, () -> new ProductoCodigoBarras(" "));
        assertThrows(EstablecimientoInvalidoException.class, () -> new EstablecimientoDireccion(null, " ", ""));
    }

    @Test
    void validaCantidadesYPreciosAlConstruirlos() {
        assertEquals(new DetalleVentaCantidad(BigDecimal.ONE), new DetalleVentaCantidad(new BigDecimal("1.00")));
        assertThrows(DetalleVentaInvalidaException.class, () -> new DetalleVentaCantidad(BigDecimal.ZERO));
        assertThrows(ProductoInvalidoException.class, () -> new ProductoPrecioVenta(new BigDecimal("-1")));
        assertThrows(ProductoInvalidoException.class, () -> new ProductoPrecioVenta(null));
        assertThrows(DetalleVentaInvalidaException.class, () -> new DetalleVentaCantidad(new BigDecimal("0.01")));
    }
}
