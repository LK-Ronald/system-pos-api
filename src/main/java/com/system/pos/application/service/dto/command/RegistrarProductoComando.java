package com.system.pos.application.service.dto.command;

import java.math.BigDecimal;

public record RegistrarProductoComando(String codigoBarras, String nombre, String marca,
                                       BigDecimal precioVenta) {}
