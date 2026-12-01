package com.system.pos.application.service.dto.result;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ResumenVenta(UUID id, Instant fecha, BigDecimal total) {}
