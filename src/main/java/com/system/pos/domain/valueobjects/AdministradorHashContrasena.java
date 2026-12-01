package com.system.pos.domain.valueobjects;

import com.system.pos.domain.exception.AdministradorInvalidoException;

public record AdministradorHashContrasena(String valor) {
    public AdministradorHashContrasena {
        if (valor == null || valor.isBlank()) {
            throw new AdministradorInvalidoException("Se requiere hash de contraseña");
        }
    }

    @Override
    public String toString() {
        return "AdministradorHashContrasena[oculto]";
    }
}
