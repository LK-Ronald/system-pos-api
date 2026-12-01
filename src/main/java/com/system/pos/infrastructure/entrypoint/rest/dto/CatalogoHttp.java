package com.system.pos.infrastructure.entrypoint.rest.dto;

import com.system.pos.application.service.dto.command.EditarProductoComando;
import com.system.pos.application.service.dto.command.RegistrarProductoComando;
import com.system.pos.application.service.dto.result.ProductoResultado;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.util.UUID;

public final class CatalogoHttp {
    private CatalogoHttp() {}

    public record ProductoRequest(@NotBlank String codigoBarras, @NotBlank String nombre, @NotBlank String marca,
                                  @NotNull @PositiveOrZero BigDecimal precioVenta) {
        public RegistrarProductoComando aComando() {
            return new RegistrarProductoComando(codigoBarras, nombre, marca, precioVenta);
        }
    }

    public record EditarProductoRequest(@NotBlank String nombre, @NotBlank String marca,
                                        @NotNull @PositiveOrZero BigDecimal precioVenta) {
        public EditarProductoComando aComando(String codigoBarras) {
            return new EditarProductoComando(codigoBarras, nombre, marca, precioVenta);
        }
    }

    public record ProductoResponse(UUID id, String codigoBarras, String nombre, String marca, BigDecimal precioVenta) {
        public static ProductoResponse de(ProductoResultado producto) {
            return new ProductoResponse(producto.id(), producto.codigoBarras(), producto.nombre(), producto.marca(),
                    producto.precioVenta());
        }
    }
}
