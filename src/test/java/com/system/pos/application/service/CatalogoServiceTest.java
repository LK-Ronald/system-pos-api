package com.system.pos.application.service;

import com.system.pos.application.port.out.EscritorCatalogo;
import com.system.pos.application.port.out.LectorCatalogo;
import com.system.pos.application.service.dto.command.EditarProductoComando;
import com.system.pos.application.service.dto.command.RegistrarProductoComando;
import com.system.pos.application.service.dto.EstablecimientoAutenticado;
import com.system.pos.application.service.dto.query.BuscarProductoConsulta;
import com.system.pos.domain.exception.ProductoExisteException;
import com.system.pos.domain.exception.ProductoNoEncontradoException;
import com.system.pos.domain.model.Producto;
import com.system.pos.domain.valueobjects.EstablecimientoId;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CatalogoServiceTest {
    private final LectorCatalogo lector = mock(LectorCatalogo.class);
    private final EscritorCatalogo escritor = mock(EscritorCatalogo.class);
    private final CatalogoService servicio = new CatalogoService(lector, escritor);
    private final EstablecimientoAutenticado local = new EstablecimientoAutenticado(EstablecimientoId.nuevo());
    private final EstablecimientoAutenticado otro = new EstablecimientoAutenticado(EstablecimientoId.nuevo());
    private final Producto producto = Producto.registrar(local.id().valor(), "001", "Arroz", "Campo", BigDecimal.TEN);

    @Test
    void buscaElMismoCodigoEnCatalogosDistintos() {
        var codigo = producto.codigoBarras();
        var productoAjeno = Producto.registrar(otro.id().valor(), "001", "Sal", "Mar", BigDecimal.ONE);
        when(lector.buscar(local.id(), Set.of(codigo))).thenReturn(Map.of(codigo, producto));
        when(lector.buscar(otro.id(), Set.of(codigo))).thenReturn(Map.of(codigo, productoAjeno));

        assertEquals(producto.id().valor(), servicio.buscar(local, new BuscarProductoConsulta("001")).id());
        assertEquals(productoAjeno.id().valor(), servicio.buscar(otro, new BuscarProductoConsulta("001")).id());
    }

    @Test
    void registraEnElEstablecimientoAutenticadoYPropagaDuplicados() {
        var comando = new RegistrarProductoComando("001", "Arroz", "Campo", BigDecimal.TEN);
        var resultado = servicio.registrar(local, comando);
        var guardado = ArgumentCaptor.forClass(Producto.class);
        verify(escritor).insertar(guardado.capture());
        assertEquals(local.id(), guardado.getValue().establecimientoId());
        assertEquals(guardado.getValue().id().valor(), resultado.id());

        doThrow(new ProductoExisteException()).when(escritor).insertar(any());
        assertThrows(ProductoExisteException.class, () -> servicio.registrar(local, comando));
    }

    @Test
    void editaElProductoPropioSinCambiarSuIdentidadNiCodigo() {
        var codigo = producto.codigoBarras();
        when(lector.buscar(local.id(), Set.of(codigo))).thenReturn(Map.of(codigo, producto));
        var esperado = producto.editar("Arroz integral", "Otra marca", BigDecimal.ONE);
        when(escritor.actualizar(esperado)).thenReturn(true);

        var resultado = servicio.editar(local, new EditarProductoComando("001", "Arroz integral", "Otra marca",
                BigDecimal.ONE));

        verify(escritor).actualizar(esperado);
        assertEquals(producto.id().valor(), resultado.id());
        assertEquals(codigo.valor(), resultado.codigoBarras());
        assertEquals("Arroz integral", resultado.nombre());
    }

    @Test
    void rechazaLaEdicionDeUnProductoAjeno() {
        var codigo = producto.codigoBarras();
        when(lector.buscar(otro.id(), Set.of(codigo))).thenReturn(Map.of(codigo, producto));

        assertThrows(ProductoNoEncontradoException.class,
                () -> servicio.editar(otro, new EditarProductoComando("001", "Otro", "Campo", BigDecimal.ONE)));
        verifyNoInteractions(escritor);
    }
}
