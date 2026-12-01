package com.system.pos.application.service.dto.result;

import java.util.UUID;

public record RegistroAdministrador(String cedula, String correo, UUID establecimientoId) {}
