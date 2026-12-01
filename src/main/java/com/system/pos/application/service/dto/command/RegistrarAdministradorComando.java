package com.system.pos.application.service.dto.command;

public record RegistrarAdministradorComando(String cedula, String correo, String contrasena,
                                             String nombreEstablecimiento, Direccion direccion) {
    public record Direccion(String calle, String manzana, String lote) {}

    @Override
    public String toString() {
        return "RegistrarAdministradorComando";
    }
}
