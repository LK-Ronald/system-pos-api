package com.system.pos.application.service;

import com.system.pos.application.port.in.ConsultarDetalleVenta;
import com.system.pos.application.port.in.ConsultarHistorialVentas;
import com.system.pos.application.port.in.RegistrarVenta;
import com.system.pos.application.port.out.LectorCatalogo;
import com.system.pos.application.port.out.LectorVentas;
import com.system.pos.application.port.out.RegistroVentas;
import com.system.pos.application.service.dto.command.RegistrarVentaComando;
import com.system.pos.application.service.dto.EstablecimientoAutenticado;
import com.system.pos.application.service.dto.query.DetalleVentaConsulta;
import com.system.pos.application.service.dto.result.ResumenVenta;
import com.system.pos.application.service.dto.result.VentaResultado;
import com.system.pos.application.service.mapper.ResultadosMapper;
import com.system.pos.domain.exception.ProductoNoEncontradoException;
import com.system.pos.domain.exception.VentaNoEncontradaException;
import com.system.pos.domain.model.DetalleVenta;
import com.system.pos.domain.model.Venta;
import com.system.pos.domain.valueobjects.DetalleVentaCantidad;
import com.system.pos.domain.valueobjects.DetalleVentaId;
import com.system.pos.domain.valueobjects.ProductoCodigoBarras;
import com.system.pos.domain.valueobjects.VentaId;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class VentasService implements RegistrarVenta, ConsultarHistorialVentas, ConsultarDetalleVenta {
    private final LectorCatalogo catalogo;
    private final RegistroVentas registro;
    private final LectorVentas lector;
    private final Clock reloj;

    public VentasService(LectorCatalogo catalogo, RegistroVentas registro, LectorVentas lector, Clock reloj) {
        this.catalogo = catalogo;
        this.registro = registro;
        this.lector = lector;
        this.reloj = reloj;
    }

    @Override
    public VentaResultado registrar(EstablecimientoAutenticado actor, RegistrarVentaComando comando) {
        var lineas = comando.lineas().stream().map(linea -> new LineaValidada(
                new ProductoCodigoBarras(linea.codigoBarras()), new DetalleVentaCantidad(linea.cantidad()))).toList();
        var codigos = lineas.stream().map(LineaValidada::codigo).collect(Collectors.toSet());
        var productos = catalogo.buscar(actor.id(), codigos);
        var detalles = new ArrayList<DetalleVenta>(lineas.size());
        for (var linea : lineas) {
            var producto = productos.get(linea.codigo());
            if (producto == null || !actor.id().equals(producto.establecimientoId())) {
                throw new ProductoNoEncontradoException();
            }
            detalles.add(new DetalleVenta(DetalleVentaId.nuevo(), producto, linea.cantidad()));
        }
        var venta = Venta.registrar(actor.id().valor(), reloj.instant(), detalles);
        registro.guardar(venta);
        return ResultadosMapper.de(venta);
    }

    @Override
    public List<ResumenVenta> consultarHistorial(EstablecimientoAutenticado actor) {
        return List.copyOf(lector.consultarHistorial(actor.id()));
    }

    @Override
    public VentaResultado consultarDetalle(EstablecimientoAutenticado actor, DetalleVentaConsulta consulta) {
        return lector.buscar(actor.id(), new VentaId(consulta.ventaId()))
                .filter(venta -> actor.id().equals(venta.establecimientoId()))
                .map(ResultadosMapper::de)
                .orElseThrow(VentaNoEncontradaException::new);
    }

    private record LineaValidada(ProductoCodigoBarras codigo, DetalleVentaCantidad cantidad) {}
}
