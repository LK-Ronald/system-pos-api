package com.system.pos.application.service;

import com.system.pos.application.port.out.LectorCatalogo;
import com.system.pos.application.port.out.LectorVentas;
import com.system.pos.application.port.out.RegistroVentas;
import com.system.pos.application.service.dto.command.RegistrarVentaComando.Linea;
import com.system.pos.application.service.dto.command.RegistrarVentaComando;
import com.system.pos.application.service.dto.EstablecimientoAutenticado;
import com.system.pos.application.service.dto.query.DetalleVentaConsulta;
import com.system.pos.application.service.dto.result.ResumenVenta;
import com.system.pos.domain.exception.DetalleVentaInvalidaException;
import com.system.pos.domain.exception.ProductoNoEncontradoException;
import com.system.pos.domain.exception.VentaNoEncontradaException;
import com.system.pos.domain.model.DetalleVenta;
import com.system.pos.domain.model.Producto;
import com.system.pos.domain.model.Venta;
import com.system.pos.domain.valueobjects.EstablecimientoId;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VentasServiceTest {
    private static final Instant FECHA = Instant.parse("2026-11-30T13:04:05Z");
    private final LectorCatalogo catalogo = mock(LectorCatalogo.class);
    private final RegistroVentas registro = mock(RegistroVentas.class);
    private final LectorVentas lector = mock(LectorVentas.class);
    private final VentasService servicio = new VentasService(catalogo, registro, lector, Clock.fixed(FECHA, ZoneOffset.UTC));
    private final EstablecimientoAutenticado local = new EstablecimientoAutenticado(EstablecimientoId.nuevo());
    private final Producto arroz = Producto.registrar(local.id().valor(), "001", "Arroz", "Campo",
            new BigDecimal("10.1"));
    private final Producto sal = Producto.registrar(local.id().valor(), "002", "Sal", "Mar", BigDecimal.TEN);

    @Test
    void guardaTodosLosDetallesJuntosConImportesYFechaDelServidor() {
        when(catalogo.buscar(local.id(), Set.of(arroz.codigoBarras(), sal.codigoBarras())))
                .thenReturn(Map.of(arroz.codigoBarras(), arroz, sal.codigoBarras(), sal));

        var resultado = servicio.registrar(local, comando());
        var guardada = ArgumentCaptor.forClass(Venta.class);
        verify(registro).guardar(guardada.capture());

        assertEquals(local.id(), guardada.getValue().establecimientoId());
        assertEquals(guardada.getValue().id().valor(), resultado.id());
        assertEquals(FECHA, resultado.fecha());
        assertEquals(new BigDecimal("14.1"), resultado.total());
        assertEquals(new BigDecimal("0.7"), resultado.detalles().get(0).cantidad());
        assertEquals(new BigDecimal("10.1"), resultado.detalles().get(0).precioUnitario());
        assertEquals(new BigDecimal("7.1"), resultado.detalles().get(0).subtotal());
        assertEquals(new BigDecimal("7.0"), resultado.detalles().get(1).subtotal());
    }

    @Test
    void noGuardaUnaVentaSiFaltaUnProductoEnElCatalogoPropio() {
        when(catalogo.buscar(local.id(), Set.of(arroz.codigoBarras(), sal.codigoBarras())))
                .thenReturn(Map.of(arroz.codigoBarras(), arroz));

        assertThrows(ProductoNoEncontradoException.class, () -> servicio.registrar(local, comando()));
        verifyNoInteractions(registro);
    }

    @Test
    void rechazaCantidadConMasDeUnDecimalAntesDeGuardar() {
        var invalido = new RegistrarVentaComando(List.of(new Linea("001", new BigDecimal("0.71"))));

        assertThrows(DetalleVentaInvalidaException.class, () -> servicio.registrar(local, invalido));
        verifyNoInteractions(catalogo, registro);
    }

    @Test
    void consultaPorEstablecimientoYConservaLosImportesHistoricos() {
        var original = DetalleVenta.de(arroz, new BigDecimal("0.7"));
        var editado = arroz.editar("Arroz integral", "Campo", new BigDecimal("20"));
        var detalle = new DetalleVenta(original.id(), editado, original.cantidad(), original.precioUnitario());
        var venta = Venta.registrar(local.id().valor(), FECHA, List.of(detalle));
        var resumen = new ResumenVenta(venta.id().valor(), FECHA, new BigDecimal("7.1"));
        var historial = new ArrayList<>(List.of(resumen));
        var otro = new EstablecimientoAutenticado(EstablecimientoId.nuevo());
        when(lector.consultarHistorial(local.id())).thenReturn(historial);
        when(lector.buscar(local.id(), venta.id())).thenReturn(Optional.of(venta));
        when(lector.buscar(otro.id(), venta.id())).thenReturn(Optional.empty());

        var consultado = servicio.consultarHistorial(local);
        historial.clear();
        assertEquals(List.of(resumen), consultado);

        var consulta = new DetalleVentaConsulta(venta.id().valor());
        var resultado = servicio.consultarDetalle(local, consulta);
        assertEquals(resumen.total(), resultado.total());
        assertEquals(new BigDecimal("10.1"), resultado.detalles().get(0).precioUnitario());
        assertThrows(VentaNoEncontradaException.class, () -> servicio.consultarDetalle(otro, consulta));
    }

    private RegistrarVentaComando comando() {
        return new RegistrarVentaComando(List.of(
                new Linea("001", new BigDecimal("0.7")), new Linea("002", new BigDecimal("0.7"))));
    }
}
