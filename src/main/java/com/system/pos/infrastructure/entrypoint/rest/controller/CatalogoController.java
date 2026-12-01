package com.system.pos.infrastructure.entrypoint.rest.controller;

import com.system.pos.application.port.in.BuscarProducto;
import com.system.pos.application.port.in.EditarProducto;
import com.system.pos.application.port.in.RegistrarProducto;
import com.system.pos.application.service.dto.query.BuscarProductoConsulta;
import com.system.pos.infrastructure.config.OpenApiConfig;
import com.system.pos.infrastructure.entrypoint.rest.dto.CatalogoHttp.EditarProductoRequest;
import com.system.pos.infrastructure.entrypoint.rest.dto.CatalogoHttp.ProductoRequest;
import com.system.pos.infrastructure.entrypoint.rest.dto.CatalogoHttp.ProductoResponse;
import com.system.pos.infrastructure.security.TokensJwt;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Catálogo")
@SecurityRequirement(name = OpenApiConfig.BEARER)
public class CatalogoController {
    private final RegistrarProducto registro;
    private final BuscarProducto consulta;
    private final EditarProducto edicion;

    public CatalogoController(RegistrarProducto registro, BuscarProducto consulta, EditarProducto edicion) {
        this.registro = registro;
        this.consulta = consulta;
        this.edicion = edicion;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar un producto en el establecimiento autenticado")
    public ResponseEntity<ProductoResponse> registrar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                                       @Valid @RequestBody ProductoRequest solicitud) {
        var producto = registro.registrar(TokensJwt.establecimientoDe(jwt), solicitud.aComando());
        var ubicacion = UriComponentsBuilder.fromPath("/api/productos").queryParam("codigoBarras", "{codigo}")
                .encode().buildAndExpand(producto.codigoBarras()).toUri();
        return ResponseEntity.created(ubicacion).body(ProductoResponse.de(producto));
    }

    @GetMapping
    @Operation(summary = "Buscar un producto del establecimiento por código de barras")
    public ProductoResponse buscar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                    @RequestParam String codigoBarras) {
        return ProductoResponse.de(consulta.buscar(TokensJwt.establecimientoDe(jwt),
                new BuscarProductoConsulta(codigoBarras)));
    }

    @PutMapping
    @Operation(summary = "Editar nombre, marca y precio de un producto por código de barras")
    public ProductoResponse editar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                    @RequestParam String codigoBarras, @Valid @RequestBody EditarProductoRequest solicitud) {
        return ProductoResponse.de(edicion.editar(TokensJwt.establecimientoDe(jwt), solicitud.aComando(codigoBarras)));
    }
}
