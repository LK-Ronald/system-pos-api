package com.system.pos.application.service.dto.command;

public record IniciarSesionComando(String correo, String contrasena) {
    @Override
    public String toString() {
        return "IniciarSesionComando";
    }
}
