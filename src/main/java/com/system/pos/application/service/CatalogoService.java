package com.system.pos.application.service;

import com.system.pos.application.port.in.BuscarProducto;
import com.system.pos.application.port.in.EditarProducto;
import com.system.pos.application.port.in.RegistrarProducto;
import com.system.pos.application.port.out.EscritorCatalogo;
import com.system.pos.application.port.out.LectorCatalogo;
import com.system.pos.application.service.dto.command.EditarProductoComando;
import com.system.pos.application.service.dto.command.RegistrarProductoComando;
import com.system.pos.application.service.dto.EstablecimientoAutenticado;
import com.system.pos.application.service.dto.query.BuscarProductoConsulta;
import com.system.pos.application.service.dto.result.ProductoResultado;
import com.system.pos.application.service.mapper.ResultadosMapper;
import com.system.pos.domain.exception.ProductoNoEncontradoException;
import com.system.pos.domain.model.Producto;
import com.system.pos.domain.valueobjects.ProductoCodigoBarras;
import java.util.Set;

public final class CatalogoService implements RegistrarProducto, EditarProducto, BuscarProducto {
    private final LectorCatalogo lector;
    private final EscritorCatalogo escritor;

    public CatalogoService(LectorCatalogo lector, EscritorCatalogo escritor) {
        this.lector = lector;
        this.escritor = escritor;
    }

    @Override
    public ProductoResultado registrar(EstablecimientoAutenticado actor, RegistrarProductoComando comando) {
        var producto = Producto.registrar(actor.id().valor(), comando.codigoBarras(), comando.nombre(),
                comando.marca(), comando.precioVenta());
        escritor.insertar(producto);
        return ResultadosMapper.de(producto);
    }

    @Override
    public ProductoResultado buscar(EstablecimientoAutenticado actor, BuscarProductoConsulta consulta) {
        return ResultadosMapper.de(buscarProducto(actor, consulta.codigoBarras()));
    }

    @Override
    public ProductoResultado editar(EstablecimientoAutenticado actor, EditarProductoComando comando) {
        var producto = buscarProducto(actor, comando.codigoBarras())
                .editar(comando.nombre(), comando.marca(), comando.precioVenta());
        if (!escritor.actualizar(producto)) {
            throw new ProductoNoEncontradoException();
        }
        return ResultadosMapper.de(producto);
    }

    private Producto buscarProducto(EstablecimientoAutenticado actor, String codigoBarras) {
        var codigo = new ProductoCodigoBarras(codigoBarras);
        var producto = lector.buscar(actor.id(), Set.of(codigo)).get(codigo);
        if (producto == null || !actor.id().equals(producto.establecimientoId())) {
            throw new ProductoNoEncontradoException();
        }
        return producto;
    }
}
