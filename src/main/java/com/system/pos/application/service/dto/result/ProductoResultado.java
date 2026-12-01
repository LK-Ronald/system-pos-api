package com.system.pos.application.service.dto.result;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductoResultado(UUID id, String codigoBarras, String nombre, String marca,
                                BigDecimal precioVenta) {}
