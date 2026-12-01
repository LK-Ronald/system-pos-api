package com.system.pos.infrastructure.entrypoint.rest.controller;

import com.system.pos.application.port.in.ConsultarDetalleVenta;
import com.system.pos.application.port.in.ConsultarHistorialVentas;
import com.system.pos.application.port.in.RegistrarVenta;
import com.system.pos.application.service.dto.query.DetalleVentaConsulta;
import com.system.pos.infrastructure.config.OpenApiConfig;
import com.system.pos.infrastructure.entrypoint.rest.dto.VentasHttp.ResumenVentaResponse;
import com.system.pos.infrastructure.entrypoint.rest.dto.VentasHttp.VentaRequest;
import com.system.pos.infrastructure.entrypoint.rest.dto.VentasHttp.VentaResponse;
import com.system.pos.infrastructure.security.TokensJwt;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ventas")
@Tag(name = "Ventas")
@SecurityRequirement(name = OpenApiConfig.BEARER)
public class VentasController {
    private final RegistrarVenta registro;
    private final ConsultarHistorialVentas historial;
    private final ConsultarDetalleVenta detalle;

    public VentasController(RegistrarVenta registro, ConsultarHistorialVentas historial, ConsultarDetalleVenta detalle) {
        this.registro = registro;
        this.historial = historial;
        this.detalle = detalle;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Confirmar y registrar una venta",
            description = "El servidor obtiene los precios del catálogo y calcula el total.")
    public ResponseEntity<VentaResponse> registrar(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                                    @Valid @RequestBody VentaRequest solicitud) {
        var venta = registro.registrar(TokensJwt.establecimientoDe(jwt), solicitud.aComando());
        return ResponseEntity.created(URI.create("/api/ventas/" + venta.id())).body(VentaResponse.de(venta));
    }

    @GetMapping
    @Operation(summary = "Consultar el historial de ventas del establecimiento")
    public List<ResumenVentaResponse> historial(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return historial.consultarHistorial(TokensJwt.establecimientoDe(jwt)).stream()
                .map(ResumenVentaResponse::de).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar el detalle de una venta propia")
    public VentaResponse detalle(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return VentaResponse.de(detalle.consultarDetalle(TokensJwt.establecimientoDe(jwt), new DetalleVentaConsulta(id)));
    }
}
